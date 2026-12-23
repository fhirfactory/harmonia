/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.passport;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.passport.PassportLedger;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.datatypes.PassportVerificationResult;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * Central Passport lifecycle service backed by provider-independent identity verification, current Role eligibility,
 * an authoritative PostgreSQL ledger, signing and mandatory audit. Identity-provider claims are not eligibility;
 * an issue or renewal is returned only after ledger mutation and required completion capture, while post-mutation
 * audit failure triggers revocation/hold handling and remains an explicit uncertain lifecycle outcome.
 */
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

    /**
     * Composes the authentication, current repository, eligibility, durable lifecycle, signing and audit boundaries.
     *
     * @param identityVerifier provider-independent verifier for external identity evidence
     * @param roleEligibility Central source of active identity-to-Role assignments
     * @param repositoryStore authoritative policy repository store
     * @param repositoryCodec canonical repository decoder and digest calculator
     * @param policyValidator complete repository validator
     * @param passportLedger transactional Passport lifecycle and currency ledger
     * @param signer Central Passport signer
     * @param verifier local Passport signature/time/currency verifier
     * @param auditCapture mandatory Kleio capture boundary
     * @param controlSignals hold/halt request port for evidence failures
     * @param clock trusted timestamp source
     * @param maximumLifetime deployment upper bound for issued Passport validity
     * @throws NullPointerException if a required dependency is absent
     * @throws IllegalArgumentException if maximumLifetime is not positive
     */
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

    /**
     * Authenticates identity, confirms current Role eligibility, signs bounded claims, requires pre-change capture,
     * persists the Passport and confirms completion capture; failed completion capture triggers revocation/hold.
     *
     * @param identityEvidence opaque external identity evidence, never logged or persisted
     * @param selectedRoleId one eligible Role in the current valid repository
     * @param lifetime requested positive duration no greater than the configured maximum
     * @return signed Passport after durable registration and confirmed completion audit
     * @throws CentralAccessDeniedException if authentication, repository, eligibility or pre-change audit fails
     * @throws IllegalArgumentException if lifetime is outside the configured bounds
     * @throws PassportAuditUnconfirmedException if post-issue evidence fails and revocation handling is invoked
     */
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

    /**
     * Verifies current Passport authority, reauthenticates its owner, rechecks Role eligibility and atomically replaces
     * the old ledger entry with a newly signed Passport; completion-audit failure triggers revocation/hold handling.
     *
     * @param current signed Passport to renew; it must remain current at verification time
     * @param identityEvidence fresh external evidence for the same identity
     * @param lifetime requested positive duration within the configured maximum
     * @return replacement Passport after ledger transaction and confirmed completion audit
     * @throws CentralAccessDeniedException if current authority, identity, repository or eligibility is not established
     * @throws IllegalArgumentException if lifetime is outside the configured bounds
     * @throws PassportAuditUnconfirmedException if post-renewal evidence cannot be confirmed
     */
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

    /**
     * Reauthenticates one current holder, checks a distinct selected Role and atomically terminates only the supplied
     * predecessor. The ledger replacement preserves any separately issued Passport records outside this transition.
     *
     * @param current signed Passport whose selected Role is changing
     * @param identityEvidence fresh external evidence for the same identity
     * @param selectedRoleId different eligible Role selected for the replacement
     * @param lifetime requested positive duration no greater than the configured maximum
     * @return signed replacement after durable predecessor termination and confirmed audit
     * @throws CentralAccessDeniedException if predecessor, identity, repository or new Role eligibility is not current
     * @throws IllegalArgumentException if the Role is absent, unchanged or lifetime is outside configured bounds
     * @throws PassportAuditUnconfirmedException if post-change evidence fails and revocation/hold handling is invoked
     */
    @Override
    public SignedPassport changeSelectedRole(SignedPassport current, String identityEvidence,
                                             String selectedRoleId, Duration lifetime) {
        if (selectedRoleId == null || selectedRoleId.isBlank()) {
            throw new IllegalArgumentException("selectedRoleId must not be blank");
        }
        PassportVerificationResult verified = verifier.verify(Objects.requireNonNull(current, "current"));
        if (!verified.valid()) {
            throw new CentralAccessDeniedException("Role transition requires current valid authority: "
                    + verified.status());
        }
        Passport predecessor = verified.verifiedPassport().orElseThrow();
        VerifiedIdentity identity = authenticate(identityEvidence);
        if (!predecessor.identityId().equals(identity.identityId())) {
            throw new CentralAccessDeniedException("authenticated identity does not own the predecessor Passport");
        }
        if (predecessor.selectedRoleId().equals(selectedRoleId)) {
            throw new IllegalArgumentException("selected Role transition must choose a different Role");
        }
        PolicyRepositoryContent content = currentContent();
        requireEligible(identity, selectedRoleId, content);
        Passport replacement = createPassport(identity, selectedRoleId, lifetime);
        SignedPassport signedReplacement = signer.sign(replacement);
        requireAudit(identity.identityId(), replacement.passportId(), "PASSPORT_SELECTED_ROLE_CHANGE_REQUESTED");
        passportLedger.replace(predecessor, replacement);
        if (!capture(identity.identityId(), replacement.passportId(), "PASSPORT_SELECTED_ROLE_CHANGED")) {
            revokeAfterAuditFailure(replacement, "PASSPORT_SELECTED_ROLE_CHANGED");
        }
        return signedReplacement;
    }

    /**
     * Reauthenticates the Passport owner, validates a bounded reason, captures the requested revocation before the
     * durable transition and confirms completion afterward; the ledger advances revocation currency on commit.
     *
     * @param passport signed Passport whose claims identify the lifecycle record to revoke
     * @param identityEvidence external evidence that must resolve to the Passport owner
     * @param reasonCode bounded uppercase non-sensitive revocation reason
     * @throws IllegalArgumentException if the reason code is malformed
     * @throws CentralAccessDeniedException if evidence, ownership or pre-change audit is not established
     * @throws PassportAuditUnconfirmedException if revocation committed but completion audit is unconfirmed
     */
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

    /** Rejects oversized/blank opaque tokens and converts verifier failures into a non-sensitive authorization denial. */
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

    /** Decodes the committed head and verifies digest plus whole-repository policy validity before eligibility checks. */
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

    /** Requires both a current Role definition and a durable assignment; authentication is never a substitute. */
    private void requireEligible(VerifiedIdentity identity, String roleId, PolicyRepositoryContent content) {
        if (roleId == null || roleId.isBlank() || !content.roles().containsKey(roleId)
                || !roleEligibility.isEligible(identity, roleId, content)) {
            throw new CentralAccessDeniedException("Themis did not establish eligibility for the selected Role");
        }
    }

    /** Requires pre-mutation Kleio capture and requests a hold if authoritative acceptance is not confirmed. */
    private void requireAudit(String actorIdentity, UUID passportId, String outcomeCode) {
        if (!capture(actorIdentity, passportId, outcomeCode)) {
            signalHold("THEMIS_PASSPORT_AUDIT_UNAVAILABLE");
            throw new CentralAccessDeniedException("mandatory Passport audit capture was not confirmed");
        }
    }

    /** Converts audit boundary runtime failures into a false result so the lifecycle caller can apply hold semantics. */
    private boolean capture(String actorIdentity, UUID passportId, String outcomeCode) {
        try {
            return auditCapture.captureConfirmed(new Occurrence(UUID.randomUUID(), clock.instant(), actorIdentity,
                    "PASSPORT_LIFECYCLE:" + passportId, outcomeCode));
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    /** Revokes newly issued authority after missing completion evidence; failed rollback of authority escalates to halt. */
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

    /** Bounds requested lifetime and truncates timestamps to PostgreSQL microsecond precision before signing. */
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

    /** Rejects non-positive deployment limits so no configuration can disable Passport expiry. */
    private static Duration validateMaximumLifetime(Duration maximumLifetime) {
        Objects.requireNonNull(maximumLifetime, "maximumLifetime");
        if (maximumLifetime.isZero() || maximumLifetime.isNegative()) {
            throw new IllegalArgumentException("maximumLifetime must be positive");
        }
        return maximumLifetime;
    }
}