/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.identity;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.RSAPublicKeySpec;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
/**
 * Provider-independent OIDC RS256 verifier using a configured issuer, audience and HTTPS/JWKS trust source. It
 * checks token bounds, signature, issuer, subject, audience and time claims, with a bounded refreshable key cache;
 * it uses no Keycloak SDK or provider DTO, and opaque evidence is never persisted or logged. This implementation
 * does not establish Harmonia Role eligibility, which remains a separate Central decision.
 */
public final class OidcJwtVerifier implements IdentityEvidenceVerifier {
    private static final int MAX_TOKEN_LENGTH = 65_536;
    private static final int MAX_JWKS_BYTES = 1_048_576;
    private static final Duration HTTP_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration KEY_CACHE_LIFETIME = Duration.ofMinutes(5);
    private final String issuer;
    private final String audience;
    private final URI jwksUri;
    private final HttpClient httpClient;
    private final CanonicalJsonCodec json;
    private final Clock clock;
    private final AtomicReference<CachedKeys> cachedKeys = new AtomicReference<>();

    /**
     * Configures the exact issuer, service audience, JWKS endpoint, bounded HTTP client, canonical parser and clock.
     *
     * @param issuer exact trusted token issuer
     * @param audience service audience required in verified claims
     * @param jwksUri configured key-set URI, restricted to HTTPS
     * @param httpClient bounded HTTP client for key retrieval
     * @param json bounded JSON parser for JWT and JWKS data
     * @param clock trusted timestamp source for claim validity
     * @throws NullPointerException if a required dependency is absent
     * @throws IllegalArgumentException if issuer/audience is blank or JWKS URI is not allowed
     */
    public OidcJwtVerifier(String issuer, String audience, URI jwksUri,
                           HttpClient httpClient, CanonicalJsonCodec json, Clock clock) {
        this.issuer = requireText(issuer, "issuer");
        this.audience = requireText(audience, "audience");
        this.jwksUri = Objects.requireNonNull(jwksUri, "jwksUri");
        validateJwksUri(jwksUri);
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient");
        this.json = Objects.requireNonNull(json, "json");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Verifies a bounded compact JWT using RS256 and the configured issuer, audience, required expiry and optional
     * not-before/issued-at claims. A cache miss or unknown key triggers one JWKS refresh; all token/provider errors
     * are returned as typed verification failures without embedding token contents.
     *
     * @param identityEvidence opaque compact OIDC token
     * @return verified issuer/subject identity and verification instant
     * @throws IdentityVerificationException if format, signature, trust, claims, time or key retrieval is invalid
     */
    @Override
    public VerifiedIdentity verify(String identityEvidence) throws IdentityVerificationException {
        if (identityEvidence == null || identityEvidence.isBlank() || identityEvidence.length() > MAX_TOKEN_LENGTH) {
            throw invalidEvidence();
        }
        String[] parts = identityEvidence.split("\\.", -1);
        if (parts.length != 3 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()
                || !isBase64Url(parts[0]) || !isBase64Url(parts[1]) || !isBase64Url(parts[2])) {
            throw invalidEvidence();
        }
        Map<String, Object> header = decodeObject(decodeSegment(parts[0]));
        if (!"RS256".equals(header.get("alg"))) {
            throw invalidEvidence();
        }
        String keyId = text(header.get("kid"));
        if (keyId == null || keyId.isBlank() || keyId.length() > 256) {
            throw invalidEvidence();
        }
        PublicKey key = lookupKey(keyId, false);
        if (key == null) {
            key = lookupKey(keyId, true);
        }
        if (key == null) {
            throw invalidEvidence();
        }
        verifySignature(key, parts);
        Map<String, Object> claims = decodeObject(decodeSegment(parts[1]));
        String tokenIssuer = text(claims.get("iss"));
        String subject = text(claims.get("sub"));
        if (!issuer.equals(tokenIssuer)) {
            throw new IdentityVerificationException("OIDC issuer does not match configured trust");
        }
        if (subject == null) {
            Object rawSubject = claims.get("sub");
            String subjectType = rawSubject == null ? "absent" : rawSubject.getClass().getSimpleName();
            throw new IdentityVerificationException("OIDC subject claim is absent or not a string ("
                    + subjectType + "); claim keys=" + claims.keySet());
        }
        if (subject.isBlank()) {
            throw invalidEvidence();
        }
        if (!hasAudience(claims.get("aud"), audience)) {
            throw new IdentityVerificationException("OIDC audience does not match the configured service");
        }
        try {
            Instant now = clock.instant();
            long expiry = numericDate(claims.get("exp"));
            if (!Instant.ofEpochSecond(expiry).isAfter(now)) {
                throw invalidEvidence();
            }
            if (claims.containsKey("nbf") && Instant.ofEpochSecond(numericDate(claims.get("nbf"))).isAfter(now)) {
                throw invalidEvidence();
            }
            if (claims.containsKey("iat") && Instant.ofEpochSecond(numericDate(claims.get("iat"))).isAfter(now)) {
                throw invalidEvidence();
            }
            return new VerifiedIdentity(issuer, subject, now);
        } catch (ArithmeticException | java.time.DateTimeException invalidTime) {
            throw invalidEvidence();
        } catch (RuntimeException unavailableClock) {
            throw new IdentityVerificationException("identity verification clock is unavailable", unavailableClock);
        }
    }

    /** Uses fresh cached keys first and refreshes once when a token refers to an unknown key ID. */
    private PublicKey lookupKey(String keyId, boolean forceRefresh) throws IdentityVerificationException {
        CachedKeys cached = cachedKeys.get();
        if (!forceRefresh && cached != null && cached.expiresAt().isAfter(clock.instant())) {
            return cached.keys().get(keyId);
        }
        Map<String, PublicKey> loaded = loadKeys();
        CachedKeys replacement = new CachedKeys(loaded, clock.instant().plus(KEY_CACHE_LIFETIME));
        cachedKeys.set(replacement);
        return replacement.keys().get(keyId);
    }

    /** Fetches and bounds JWKS, accepting only unique RSA signing keys with a minimum modulus size. */
    private Map<String, PublicKey> loadKeys() throws IdentityVerificationException {
        HttpRequest request = HttpRequest.newBuilder(jwksUri).timeout(HTTP_TIMEOUT).GET().build();
        HttpResponse<InputStream> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IdentityVerificationException("identity authority request was interrupted", interrupted);
        } catch (Exception unavailable) {
            throw new IdentityVerificationException("identity authority is unavailable", unavailable);
        }
        byte[] body;
        try (InputStream input = response.body()) {
            if (response.statusCode() != 200) {
                throw new IdentityVerificationException("identity authority returned an unusable key set");
            }
            body = input.readNBytes(MAX_JWKS_BYTES + 1);
        } catch (IdentityVerificationException failure) {
            throw failure;
        } catch (IOException unavailable) {
            throw new IdentityVerificationException("identity authority key set could not be read", unavailable);
        }
        if (body.length == 0 || body.length > MAX_JWKS_BYTES) {
            throw new IdentityVerificationException("identity authority key set exceeds its configured bound");
        }
        try {
            Map<String, Object> jwks = decodeObject(body);
            Object rawKeys = jwks.get("keys");
            if (!(rawKeys instanceof List<?> keys) || keys.isEmpty() || keys.size() > 256) {
                throw new IllegalArgumentException("invalid key set");
            }
            Map<String, PublicKey> result = new HashMap<>();
            for (Object rawKey : keys) {
                Map<String, Object> fields = asObject(rawKey);
                if (!"RSA".equals(fields.get("kty"))
                        || fields.containsKey("alg") && !"RS256".equals(fields.get("alg"))
                        || fields.containsKey("use") && !"sig".equals(fields.get("use"))) {
                    continue;
                }
                String keyId = text(fields.get("kid"));
                String modulusText = text(fields.get("n"));
                String exponentText = text(fields.get("e"));
                if (keyId == null || modulusText == null || exponentText == null) {
                    continue;
                }
                byte[] modulus = Base64.getUrlDecoder().decode(modulusText);
                byte[] exponent = Base64.getUrlDecoder().decode(exponentText);
                BigInteger n = new BigInteger(1, modulus);
                BigInteger e = new BigInteger(1, exponent);
                if (n.bitLength() < 2048 || n.bitLength() > 8192 || e.signum() <= 0) {
                    continue;
                }
                PublicKey key = KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(n, e));
                if (result.putIfAbsent(keyId, key) != null) {
                    throw new IllegalArgumentException("duplicate key identifier in JWKS");
                }
            }
            if (result.isEmpty()) {
                throw new IllegalArgumentException("no usable RSA verification keys");
            }
            return Map.copyOf(result);
        } catch (Exception invalid) {
            throw new IdentityVerificationException("identity authority key set is invalid", invalid);
        }
    }

    /** Verifies the JWT's exact ASCII header.payload bytes rather than a reserialized JSON representation. */
    private static void verifySignature(PublicKey key, String[] parts) throws IdentityVerificationException {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(key);
            signature.update((parts[0] + "." + parts[1]).getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            if (!signature.verify(decodeSegment(parts[2]))) {
                throw invalidEvidence();
            }
        } catch (IdentityVerificationException failure) {
            throw failure;
        } catch (Exception invalid) {
            throw new IdentityVerificationException("identity evidence signature is invalid", invalid);
        }
    }

    private static byte[] decodeSegment(String segment) throws IdentityVerificationException {
        try {
            return Base64.getUrlDecoder().decode(segment);
        } catch (IllegalArgumentException invalid) {
            throw new IdentityVerificationException("identity evidence encoding is invalid", invalid);
        }
    }

    private Map<String, Object> decodeObject(byte[] bytes) throws IdentityVerificationException {
        try {
            return asObject(json.decode(bytes));
        } catch (RuntimeException invalid) {
            throw new IdentityVerificationException("identity evidence document is invalid", invalid);
        }
    }

    private static Map<String, Object> asObject(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("expected object");
        }
        Map<String, Object> result = new HashMap<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!(entry.getKey() instanceof String key)) {
                throw new IllegalArgumentException("expected string key");
            }
            result.put(key, entry.getValue());
        }
        return result;
    }

    private static boolean hasAudience(Object claim, String expected) {
        if (claim instanceof String audience) {
            return expected.equals(audience);
        }
        if (claim instanceof List<?> audiences) {
            return audiences.stream().anyMatch(expected::equals);
        }
        return false;
    }

    private static long numericDate(Object value) throws IdentityVerificationException {
        if (!(value instanceof BigDecimal decimal)) {
            throw invalidEvidence();
        }
        try {
            return decimal.longValueExact();
        } catch (ArithmeticException invalid) {
            throw new IdentityVerificationException("identity evidence time claim is invalid", invalid);
        }
    }

    private static String text(Object value) {
        return value instanceof String text ? text : null;
    }

    private static boolean isBase64Url(String value) {
        return value.matches("[A-Za-z0-9_-]+") && value.length() % 4 != 1;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }

    private static void validateJwksUri(URI uri) {
        String scheme = uri.getScheme();
        boolean secure = "https".equalsIgnoreCase(scheme);
        boolean localHttp = "http".equalsIgnoreCase(scheme)
                && ("localhost".equalsIgnoreCase(uri.getHost()) || "127.0.0.1".equals(uri.getHost())
                || "::1".equals(uri.getHost()));
        if ((!secure && !localHttp) || uri.getHost() == null || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("JWKS URI must use HTTPS except for loopback integration tests");
        }
    }

    private static IdentityVerificationException invalidEvidence() {
        return new IdentityVerificationException("external identity evidence is invalid or expired");
    }

    private record CachedKeys(Map<String, PublicKey> keys, Instant expiresAt) {
    }
}