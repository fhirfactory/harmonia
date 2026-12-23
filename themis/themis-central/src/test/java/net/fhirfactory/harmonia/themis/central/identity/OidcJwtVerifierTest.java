/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.identity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.Test;
/** Tests provider-independent JWT validation against generated RSA keys and a bounded local JWKS endpoint. */
class OidcJwtVerifierTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private final CanonicalJsonCodec json = new CanonicalJsonCodec();

    @Test
    void verifierChecksIssuerAudienceSignatureExpiryAndRefreshesUnknownSigningKeys() throws Exception {
        KeyPair firstKey = keyPair();
        KeyPair rotatedKey = keyPair();
        AtomicReference<byte[]> jwks = new AtomicReference<>(jwks("key-1", firstKey));
        HttpServer server = server(jwks);
        try {
            server.start();
            URI jwksUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/jwks");
            String issuer = "http://127.0.0.1:" + server.getAddress().getPort() + "/realms/test";
            OidcJwtVerifier verifier = verifier(issuer, "themis-api", jwksUri);
            String valid = token(firstKey, "key-1", issuer, "themis-api", NOW.plusSeconds(90));

            VerifiedIdentity identity = verifier.verify(valid);
            assertEquals(issuer, identity.issuer());
            assertEquals("alice", identity.subject());
            assertNotEquals("alice", identity.identityId());
            assertTrue(identity.toString().contains("redacted"));

            String wrongAudience = token(firstKey, "key-1", issuer, "other-api", NOW.plusSeconds(90));
            String expired = token(firstKey, "key-1", issuer, "themis-api", NOW.minusSeconds(1));
            assertThrows(IdentityVerificationException.class, () -> verifier.verify(wrongAudience));
            assertThrows(IdentityVerificationException.class, () -> verifier.verify(expired));

            jwks.set(jwks("key-2", rotatedKey));
            String rotatedToken = token(rotatedKey, "key-2", issuer, "themis-api", NOW.plusSeconds(90));
            assertEquals("alice", verifier.verify(rotatedToken).subject());
            char replacement = valid.charAt(valid.length() - 1) == 'A' ? 'B' : 'A';
            String tampered = valid.substring(0, valid.length() - 1) + replacement;
            assertThrows(IdentityVerificationException.class, () -> verifier.verify(tampered));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void verifierRejectsMalformedJsonAndDuplicateClaimKeys() throws Exception {
        KeyPair key = keyPair();
        AtomicReference<byte[]> jwks = new AtomicReference<>(jwks("key-1", key));
        HttpServer server = server(jwks);
        try {
            server.start();
            URI jwksUri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/jwks");
            String issuer = "http://127.0.0.1:" + server.getAddress().getPort() + "/realms/test";
            OidcJwtVerifier verifier = verifier(issuer, "themis-api", jwksUri);
            String duplicateClaims = sign(key, "key-1",
                    "{\"alg\":\"RS256\",\"kid\":\"key-1\"}",
                    "{\"iss\":\"" + issuer + "\",\"iss\":\"" + issuer
                            + "\",\"sub\":\"alice\",\"aud\":\"themis-api\",\"exp\":1767225690}");

            assertThrows(IdentityVerificationException.class, () -> verifier.verify(duplicateClaims));
        } finally {
            server.stop(0);
        }
    }

    private OidcJwtVerifier verifier(String issuer, String audience, URI jwksUri) {
        HttpClient client = HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(2)).build();
        return new OidcJwtVerifier(issuer, audience, jwksUri, client, json, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private byte[] jwks(String keyId, KeyPair pair) {
        RSAPublicKey key = (RSAPublicKey) pair.getPublic();
        return json.encode(Map.of("keys", List.of(Map.of("kty", "RSA", "alg", "RS256", "kid", keyId,
                "use", "sig", "n", base64Unsigned(key.getModulus()), "e", base64Unsigned(key.getPublicExponent())))));
    }

    private String token(KeyPair pair, String keyId, String issuer, String audience, Instant expiresAt)
            throws Exception {
        String header = new String(json.encode(Map.of("alg", "RS256", "kid", keyId, "typ", "JWT")),
                StandardCharsets.UTF_8);
        String claims = new String(json.encode(Map.of("iss", issuer, "sub", "alice", "aud", audience,
                "iat", NOW.getEpochSecond(), "exp", expiresAt.getEpochSecond())), StandardCharsets.UTF_8);
        return sign(pair, keyId, header, claims);
    }

    private static String sign(KeyPair pair, String keyId, String header, String claims) throws Exception {
        String first = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(header.getBytes(StandardCharsets.UTF_8));
        String second = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(claims.getBytes(StandardCharsets.UTF_8));
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(pair.getPrivate());
        signer.update((first + "." + second).getBytes(StandardCharsets.US_ASCII));
        return first + "." + second + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(signer.sign());
    }

    private static HttpServer server(AtomicReference<byte[]> body) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/jwks", exchange -> {
            byte[] response = body.get();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            try (var output = exchange.getResponseBody()) {
                output.write(response);
            }
        });
        return server;
    }

    private static KeyPair keyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private static String base64Unsigned(BigInteger value) {
        byte[] bytes = value.toByteArray();
        if (bytes[0] == 0) {
            bytes = java.util.Arrays.copyOfRange(bytes, 1, bytes.length);
        }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}