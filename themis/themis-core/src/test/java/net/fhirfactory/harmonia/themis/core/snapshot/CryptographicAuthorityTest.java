/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.snapshot;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportCurrency;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportCurrencyStatus;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotVerificationException;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
/** Proves cryptographic repository and Passport verification against actual JDK Ed25519 keys. */
class CryptographicAuthorityTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private final Ed25519SignatureService signatures = new Ed25519SignatureService();
    private final CanonicalJsonCodec json = new CanonicalJsonCodec();
    private final PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);

    @Test
    @DisplayName("THEMIS-PASS-0008.04 Signed snapshot trust rotation retires the old key")
    void fullRepositorySnapshotVerifiesAndKeyRotationRetiresOldSigner() throws Exception {
        KeyPair signer = keyPair();
        KeyPair replacement = keyPair();
        SnapshotSigner snapshotSigner = new SnapshotSigner(signer.getPrivate(), "central-key-1",
                repositoryCodec, new PolicyValidator(), signatures);
        SignedSnapshot snapshot = snapshotSigner.sign(content(), 4);
        AtomicReference<TrustAnchors> anchors = new AtomicReference<>(
                new TrustAnchors(Map.of("central-key-1", signer.getPublic())));
        CryptographicSnapshotVerifier verifier = new CryptographicSnapshotVerifier(anchors::get,
                repositoryCodec, new PolicyValidator(), signatures);

        PolicyRepositoryContent decoded = verifier.verify(snapshot);
        assertArrayEquals(snapshot.canonicalContent(), repositoryCodec.encode(decoded));

        anchors.set(new TrustAnchors(Map.of("central-key-2", replacement.getPublic())));
        assertThrows(SnapshotVerificationException.class, () -> verifier.verify(snapshot));
    }

    @Test
    @DisplayName("THEMIS-PASS-0008.01 and .02 Snapshot signature and revision binding")
    void snapshotSignatureBindsRevisionAndRejectsTampering() throws Exception {
        KeyPair pair = keyPair();
        SnapshotSigner signer = new SnapshotSigner(pair.getPrivate(), "central-key",
                repositoryCodec, new PolicyValidator(), signatures);
        SignedSnapshot valid = signer.sign(content(), 7);
        CryptographicSnapshotVerifier verifier = new CryptographicSnapshotVerifier(
                () -> new TrustAnchors(Map.of("central-key", pair.getPublic())),
                repositoryCodec, new PolicyValidator(), signatures);
        SignedSnapshot wrongRevision = new SignedSnapshot(
                new RepositoryRevision(8, valid.revision().contentSha256()), valid.keyId(),
                valid.canonicalContent(), valid.signature());
        byte[] signature = valid.signature();
        signature[0] ^= 0x40;
        SignedSnapshot modifiedSignature = new SignedSnapshot(valid.revision(), valid.keyId(),
                valid.canonicalContent(), signature);

        assertThrows(SnapshotVerificationException.class, () -> verifier.verify(wrongRevision));
        assertThrows(SnapshotVerificationException.class, () -> verifier.verify(modifiedSignature));
    }

    @Test
    @DisplayName("THEMIS-PASS-0008.05 and .06 Passport expiry and unavailable currency")
    void passportVerificationChecksSignatureTimeCurrencyAndRevocation() throws Exception {
        KeyPair signer = keyPair();
        AtomicReference<TrustAnchors> anchors = new AtomicReference<>(
                new TrustAnchors(Map.of("passport-key", signer.getPublic())));
        PassportSigner passportSigner = new PassportSigner(signer.getPrivate(), "passport-key",
                new PassportCodec(json), signatures);
        SignedPassport signed = passportSigner.sign(passport(NOW.minusSeconds(30), NOW.plusSeconds(60)));
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        PassportVerifier currentVerifier = passportVerifier(anchors, clock, ignored -> PassportCurrencyStatus.CURRENT);

        assertEquals(PassportVerificationStatus.VALID, currentVerifier.verify(signed).status());
        assertEquals(PassportVerificationStatus.EXPIRED,
                currentVerifier.verify(passportSigner.sign(passport(NOW.minusSeconds(60), NOW))).status());
        assertEquals(PassportVerificationStatus.NOT_YET_VALID,
                currentVerifier.verify(passportSigner.sign(passport(NOW.plusSeconds(1), NOW.plusSeconds(60)))).status());
        assertEquals(PassportVerificationStatus.REVOKED,
                passportVerifier(anchors, clock, ignored -> PassportCurrencyStatus.REVOKED).verify(signed).status());
        assertEquals(PassportVerificationStatus.STALE,
                passportVerifier(anchors, clock, ignored -> PassportCurrencyStatus.STALE).verify(signed).status());
        assertEquals(PassportVerificationStatus.AUTHORITY_UNAVAILABLE,
                passportVerifier(anchors, clock, ignored -> PassportCurrencyStatus.UNAVAILABLE).verify(signed).status());
    }

    @Test
    @DisplayName("THEMIS-PASS-0008.01, .03 and .04 Passport signature, claim and trust changes")
    void passportRejectsClaimSubstitutionInvalidSignaturesAndRetiredKeys() throws Exception {
        KeyPair signer = keyPair();
        KeyPair replacement = keyPair();
        AtomicReference<TrustAnchors> anchors = new AtomicReference<>(
                new TrustAnchors(Map.of("passport-key", signer.getPublic())));
        PassportCodec codec = new PassportCodec(json);
        PassportSigner passportSigner = new PassportSigner(signer.getPrivate(), "passport-key", codec, signatures);
        SignedPassport signed = passportSigner.sign(passport(NOW.minusSeconds(30), NOW.plusSeconds(60)));
        Passport substituted = new Passport(UUID.randomUUID(), "issuer|different", "role-1",
                NOW.minusSeconds(30), NOW.plusSeconds(60), 3);
        PassportVerifier verifier = passportVerifier(anchors, Clock.fixed(NOW, ZoneOffset.UTC),
                ignored -> PassportCurrencyStatus.CURRENT);
        byte[] changedSignature = signed.signature();
        changedSignature[0] ^= 0x01;
        SignedPassport tampered = new SignedPassport(signed.passport(), signed.keyId(),
                signed.canonicalClaims(), changedSignature);
        SignedPassport changedClaims = new SignedPassport(substituted, signed.keyId(),
                signed.canonicalClaims(), signed.signature());

        assertEquals(PassportVerificationStatus.INVALID_SIGNATURE, verifier.verify(tampered).status());
        assertEquals(PassportVerificationStatus.MALFORMED, verifier.verify(changedClaims).status());
        anchors.set(new TrustAnchors(Map.of("replacement-key", replacement.getPublic())));
        assertEquals(PassportVerificationStatus.UNKNOWN_KEY, verifier.verify(signed).status());
    }

    private PassportVerifier passportVerifier(AtomicReference<TrustAnchors> anchors, Clock clock,
                                                net.fhirfactory.harmonia.themis.core.passport.PassportCurrency currency) {
        return new PassportVerifier(anchors::get, new PassportCodec(json), signatures, currency, clock);
    }

    private static Passport passport(Instant issuedAt, Instant expiresAt) {
        return new Passport(UUID.fromString("f2d89621-99bf-41e9-942b-8d16c44b5064"),
                "issuer|subject", "role-1", issuedAt, expiresAt, 3);
    }

    private static KeyPair keyPair() throws Exception {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    private static PolicyRepositoryContent content() {
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), List.of(TopicMask.all()),
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                List.of(TopicMask.all()), TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("item", "Item", List.of(concern),
                List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                Map.of("policy", new NamedPolicy("policy", "Policy")), Map.of("item", item),
                Map.of("profile", new AuthorisationProfile("profile", "Profile", List.of("item"), List.of())),
                Map.of("role", new Role("role", "Role", List.of(), List.of("profile"))));
    }
}