/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.passport;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.time.temporal.ChronoUnit;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.passport.PassportLedger;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.datatypes.PassportVerificationResult;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleEligibility;
/** Central Passport issue, renewal and self-revocation service using provider-independent identity evidence. */
public final class PassportService implements PassportAuthority {
    private final IdentityEvidenceVerifier identityVerifier;
    private final IdentityRoleEligibility roleEligibility;
    private final PolicyRepositoryStore repositoryStore;
    private final PolicyRepositoryCodec repositoryCodec;
    private final PolicyValidator policyValidator;
    private final PassportLedger passportLedger;
    private final PassportSigner signer;
    private final PassportVerifier verifier;
    private final MandatoryAuditCapture auditCapture;
    private final ControlSignalSink controlSignals;
    private final Clock clock;
    private final Duration maximumLifetime;

    public PassportService(IdentityEvidenceVerifier identityVerifier,
                           IdentityRoleEligibility roleEligibility,
                           PolicyRepositoryStore repositoryStore,
                           PolicyRepositoryCodec repositoryCodec,
                           PolicyValidator policyValidator,
                           PassportLedger passportLedger,
                           PassportSigner signer,
                           PassportVerifier verifier,
                           MandatoryAuditCapture auditCapture,
                           ControlSignalSink controlSignals,
                           Clock clock,
                           Duration maximumLifetime) {
        this.identityVerifier = Objects.requireNonNull(identityVerifier, "identityVerifier");
        this.roleEligibility = Objects.requireNonNull(roleEligibility, "roleEligibility");
        this.repositoryStore = Objects.requireNonNull(repositoryStore, "repositoryStore");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
        this.passportLedger = Objects.requireNonNull(passportLedger, "passportLedger");
        this.signer = Objects.requireNonNull(signer, "signer");
        this.verifier = Objects.requireNonNull(verifier, "verifier");
        this.auditCapture = Objects.requireNonNull(auditCapture, "auditCapture");
        this.controlSignals = Objects.requireNonNull(controlSignals, "controlSignals");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumLifetime = validateMaximumLifetime(maximumLifetime);
    }

    @Override
    public SignedPassport issue(String identityEvidence, String selectedRoleId, Duration lifetime) {
        VerifiedIdentity identity = authenticate(identityEvidence);
        PolicyRepositoryContent content = currentContent();
        requireEligible(identity, selectedRoleId, content);
        Passport passport = createPassport(identity, selectedRoleId, lifetime);
        SignedPassport signed = signer.sign(passport);
        requireAudit(identity.identityId(), passport.passportId(), "PASSPORT_ISSUE_REQUESTED");
        passportLedger.register(passport);
        if (!capture(identity.identityId(), passport.passportId(), "PASSPORT_ISSUED")) {
            revokeAfterAuditFailure(passport, "PASSPORT_ISSUED");
        }
        return signed;
    }

    @Override
    public SignedPassport renew(SignedPassport current, String identityEvidence, Duration lifetime) {
        PassportVerificationResult verified = verifier.verify(current);
        if (!verified.valid()) {
            throw new CentralAccessDeniedException("Passport renewal requires current valid authority: "
                    + verified.status());
        }
        Passport existing = verified.verifiedPassport().orElseThrow();
        VerifiedIdentity identity = authenticate(identityEvidence);
        if (!existing.identityId().equals(identity.identityId())) {
            throw new CentralAccessDeniedException("authenticated identity does not own the Passport");
        }
        PolicyRepositoryContent content = currentContent();
        requireEligible(identity, existing.selectedRoleId(), content);
        Passport replacement = createPassport(identity, existing.selectedRoleId(), lifetime);
        SignedPassport signedReplacement = signer.sign(replacement);
        requireAudit(identity.identityId(), replacement.passportId(), "PASSPORT_RENEW_REQUESTED");
        passportLedger.replace(existing, replacement);
        if (!capture(identity.identityId(), replacement.passportId(), "PASSPORT_RENEWED")) {
            revokeAfterAuditFailure(replacement, "PASSPORT_RENEWED");
        }
        return signedReplacement;
    }

    @Override
    public void revoke(SignedPassport passport, String identityEvidence, String reasonCode) {
        if (reasonCode == null || !reasonCode.matches("[A-Z0-9_]{1,64}")) {
            throw new IllegalArgumentException("reasonCode has an invalid format");
        }
        Passport claims = Objects.requireNonNull(passport, "passport").passport();
        VerifiedIdentity identity = authenticate(identityEvidence);
        if (!claims.identityId().equals(identity.identityId())) {
            throw new CentralAccessDeniedException("authenticated identity does not own the Passport");
        }
        requireAudit(identity.identityId(), claims.passportId(), "PASSPORT_REVOCATION_REQUESTED");
        passportLedger.revoke(claims, reasonCode);
        if (!capture(identity.identityId(), claims.passportId(), "PASSPORT_REVOKED")) {
            signalHold("THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE");
            throw new PassportAuditUnconfirmedException(claims.passportId(), "PASSPORT_REVOKED", null);
        }
    }

    private VerifiedIdentity authenticate(String identityEvidence) {
        if (identityEvidence == null || identityEvidence.isBlank() || identityEvidence.length() > 65_536) {
            throw new CentralAccessDeniedException("identity evidence is missing or outside the accepted bound");
        }
        try {
            VerifiedIdentity identity = identityVerifier.verify(identityEvidence);
            if (identity == null) {
                throw new CentralAccessDeniedException("external identity evidence was not verified");
            }
            return identity;
        } catch (IdentityVerificationException failure) {
            throw new CentralAccessDeniedException("external identity evidence was not verified");
        }
    }

    private PolicyRepositoryContent currentContent() {
        StoredPolicyRevision stored = repositoryStore.current().orElseThrow(() ->
                new CentralAccessDeniedException("Passport authority requires an established repository"));
        try {
            PolicyRepositoryContent content = repositoryCodec.decode(stored.canonicalContent());
            if (!repositoryCodec.sha256(content).equals(stored.revision().contentSha256())) {
                throw new CentralAccessDeniedException("current repository integrity could not be established");
            }
            PolicyValidationResult result = policyValidator.validate(content);
            if (!result.valid()) {
                throw new CentralAccessDeniedException("current repository policy is invalid");
            }
            return content;
        } catch (IllegalArgumentException invalid) {
            throw new CentralAccessDeniedException("current repository content could not be verified");
        }
    }

    private void requireEligible(VerifiedIdentity identity, String roleId, PolicyRepositoryContent content) {
        if (roleId == null || roleId.isBlank() || !content.roles().containsKey(roleId)
                || !roleEligibility.isEligible(identity, roleId, content)) {
            throw new CentralAccessDeniedException("Themis did not establish eligibility for the selected Role");
        }
    }

    private void requireAudit(String actorIdentity, UUID passportId, String outcomeCode) {
        if (!capture(actorIdentity, passportId, outcomeCode)) {
            signalHold("THEMIS_PASSPORT_AUDIT_UNAVAILABLE");
            throw new CentralAccessDeniedException("mandatory Passport audit capture was not confirmed");
        }
    }

    private boolean capture(String actorIdentity, UUID passportId, String outcomeCode) {
        try {
            return auditCapture.captureConfirmed(new Occurrence(UUID.randomUUID(), clock.instant(), actorIdentity,
                    "PASSPORT_LIFECYCLE:" + passportId, outcomeCode));
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private void revokeAfterAuditFailure(Passport passport, String operationCode) {
        signalHold("THEMIS_PASSPORT_AUDIT_UNAVAILABLE");
        try {
            passportLedger.revoke(passport, "AUDIT_UNCONFIRMED");
        } catch (RuntimeException revokeFailure) {
            signalSystemHalt("THEMIS_PASSPORT_REVOCATION_UNRESOLVED");
            throw new PassportAuditUnconfirmedException(passport.passportId(), operationCode, revokeFailure);
        }
        throw new PassportAuditUnconfirmedException(passport.passportId(), operationCode, null);
    }

    private void signalHold(String reasonCode) {
        try {
            controlSignals.request(ControlSignal.HOLD_GLOBAL, reasonCode);
        } catch (RuntimeException ignored) {
            // The local path still fails closed when the external control signal is unavailable.
        }
    }

    private void signalSystemHalt(String reasonCode) {
        try {
            controlSignals.request(ControlSignal.SYSTEM_HALT, reasonCode);
        } catch (RuntimeException ignored) {
            // The lifecycle remains non-permissive even if the downstream signal cannot be delivered.
        }
    }

    private Passport createPassport(VerifiedIdentity identity, String roleId, Duration lifetime) {
        if (lifetime == null || lifetime.isZero() || lifetime.isNegative() || lifetime.compareTo(maximumLifetime) > 0) {
            throw new IllegalArgumentException("Passport lifetime is outside the configured bound");
        }
        Instant issuedAt = clock.instant().truncatedTo(ChronoUnit.MICROS);
        Instant expiresAt;
        try {
            expiresAt = issuedAt.plus(lifetime).truncatedTo(ChronoUnit.MICROS);
        } catch (ArithmeticException overflow) {
            throw new IllegalArgumentException("Passport lifetime exceeds the supported time range", overflow);
        }
        return new Passport(UUID.randomUUID(), identity.identityId(), roleId,
                issuedAt, expiresAt, passportLedger.currentAuthorityEpoch());
    }

    private static Duration validateMaximumLifetime(Duration maximumLifetime) {
        Objects.requireNonNull(maximumLifetime, "maximumLifetime");
        if (maximumLifetime.isZero() || maximumLifetime.isNegative()) {
            throw new IllegalArgumentException("maximumLifetime must be positive");
        }
        return maximumLifetime;
    }
}