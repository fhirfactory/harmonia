/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.api.repository.PolicyRepositoryManagement;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.datatypes.PassportVerificationResult;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * Central application service for authorized full-repository updates and signed snapshots. It validates candidates,
 * verifies current Passport and policy authority, delegates compare-and-set/idempotency to the durable store, and
 * places mandatory audit capture around the mutation. A committed update with unconfirmed completion audit is
 * reported as a distinct reconciliation state and requests a global hold.
 */
public final class PolicyRepositoryManagementService implements PolicyRepositoryManagement {
    private final PolicyRepositoryStore store;
    private final PolicyRepositoryCodec codec;
    private final PolicyValidator validator;
    private final PassportVerifier passportVerifier;
    private final RepositoryOperationAuthorizer operationAuthorizer;
    private final SnapshotSigner snapshotSigner;
    private final MandatoryAuditCapture auditCapture;
    private final ControlSignalSink controlSignals;

    /**
     * Composes the authoritative store with policy, Passport, snapshot-signing and audit/control boundaries.
     *
     * @param store durable Central revision store with CAS and operation-ID reconciliation
     * @param codec canonical repository encoder/decoder and digest source
     * @param validator full candidate and persisted-content validator
     * @param passportVerifier trusted Passport lifecycle verifier
     * @param operationAuthorizer current-policy gate for LOAD and READ operations
     * @param snapshotSigner full snapshot signer
     * @param auditCapture mandatory Kleio capture port
     * @param controlSignals hold request port for integrity/evidence failures
     * @throws NullPointerException if a required dependency is absent
     */
    public PolicyRepositoryManagementService(PolicyRepositoryStore store,
                                             PolicyRepositoryCodec codec,
                                             PolicyValidator validator,
                                             PassportVerifier passportVerifier,
                                             RepositoryOperationAuthorizer operationAuthorizer,
                                             SnapshotSigner snapshotSigner,
                                             MandatoryAuditCapture auditCapture,
                                             ControlSignalSink controlSignals) {
        this.store = Objects.requireNonNull(store, "store");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.passportVerifier = Objects.requireNonNull(passportVerifier, "passportVerifier");
        this.operationAuthorizer = Objects.requireNonNull(operationAuthorizer, "operationAuthorizer");
        this.snapshotSigner = Objects.requireNonNull(snapshotSigner, "snapshotSigner");
        this.auditCapture = Objects.requireNonNull(auditCapture, "auditCapture");
        this.controlSignals = Objects.requireNonNull(controlSignals, "controlSignals");
    }

    /**
     * Validates and authorizes a complete candidate, requires a known current head, captures pre-change audit,
     * commits against the expected revision and then confirms completion audit. Store conflicts and uncertain
     * commits are preserved; an audit failure after commit raises {@link RepositoryAuditUnconfirmedException}.
     *
     * @param content full candidate content for one release
     * @param operationId idempotency key for this exact actor/content operation
     * @param expectedCurrentRevision required current sequence for CAS
     * @param actor signed Passport used for current identity and LOAD authorization
     * @return committed revision bound to canonical bytes
     * @throws IllegalArgumentException if candidate content is invalid
     * @throws CentralAccessDeniedException if repository, Passport, policy or required audit authority is absent
     * @throws ConcurrentRevisionException if the expected head changed
     * @throws RepositoryCommitUncertainException if commit status cannot be reconciled
     * @throws RepositoryAuditUnconfirmedException if commit succeeded but completion capture is unconfirmed
     */
    @Override
    public RepositoryRevision load(PolicyRepositoryContent content, UUID operationId,
                                   long expectedCurrentRevision, SignedPassport actor) {
        Objects.requireNonNull(operationId, "operationId");
        PolicyValidationResult validation = validator.validate(content);
        if (!validation.valid()) {
            throw new IllegalArgumentException("repository candidate is invalid: "
                    + validation.issues().getFirst().code());
        }
        StoredPolicyRevision current = store.current().orElseThrow(() ->
                new CentralAccessDeniedException("initial repository load requires restricted Bootstrap authority"));
        requireCurrentPassport(actor);
        PolicyRepositoryContent currentContent = decodeCurrent(current);
        requirePermit(operationAuthorizer.authorize(actor.passport(), RepositoryOperation.LOAD,
                currentContent, current.revision()));
        requireAudit(actor.passport().identityId(), "POLICY_REPOSITORY_LOAD_REQUESTED", operationId.toString());
        byte[] candidate = codec.encode(content);
        RepositoryRevision committed;
        try {
            committed = store.commit(candidate, codec.sha256(content), operationId,
                    actor.passport().identityId(), expectedCurrentRevision);
        } catch (RuntimeException failed) {
            if (!capture(actor.passport().identityId(), "POLICY_REPOSITORY_LOAD_FAILED", operationId.toString())) {
                signalIntegrityFailure("THEMIS_REPOSITORY_AUDIT_UNAVAILABLE");
            }
            throw failed;
        }
        Occurrence completion;
        try {
            completion = store.releaseOccurrence(operationId, committed);
        } catch (RuntimeException unavailable) {
            signalIntegrityFailure("THEMIS_REPOSITORY_AUDIT_UNCONFIRMED");
            throw new RepositoryAuditUnconfirmedException(operationId, committed);
        }
        if (!capture(completion)) {
            signalIntegrityFailure("THEMIS_REPOSITORY_AUDIT_UNCONFIRMED");
            throw new RepositoryAuditUnconfirmedException(operationId, committed);
        }
        store.confirmEligibility(operationId, committed, completion.occurrenceId());
        return committed;
    }

    /**
     * Verifies requester and current content, authorizes READ, signs the exact current revision, checks digest
     * correspondence and captures issuance evidence before returning the snapshot.
     *
     * @param requester signed Passport requesting the complete repository
     * @return signed full repository snapshot bound to the committed revision
     * @throws CentralAccessDeniedException if Passport, repository, policy or required audit cannot be established
     * @throws IllegalStateException if stored or signed content fails integrity checks
     */
    @Override
    public SignedSnapshot currentSnapshot(SignedPassport requester) {
        requireCurrentPassport(requester);
        StoredPolicyRevision current = store.current().orElseThrow(() ->
                new CentralAccessDeniedException("repository is not established"));
        PolicyRepositoryContent content = decodeCurrent(current);
        requirePermit(operationAuthorizer.authorize(requester.passport(), RepositoryOperation.READ,
                content, current.revision()));
        SignedSnapshot snapshot = snapshotSigner.sign(content, current.revision().number());
        if (!snapshot.revision().contentSha256().equals(current.revision().contentSha256())) {
            signalIntegrityFailure("THEMIS_REPOSITORY_INTEGRITY_FAILURE");
            throw new IllegalStateException("signed repository digest differs from the authoritative head");
        }
        requireAudit(requester.passport().identityId(), "POLICY_REPOSITORY_SNAPSHOT_ISSUED",
                current.revision().number() + ":" + current.revision().contentSha256());
        return snapshot;
    }

    /** Rejects a missing, invalid, expired or stale Passport before any repository operation. */
    private void requireCurrentPassport(SignedPassport passport) {
        PassportVerificationResult result = passportVerifier.verify(passport);
        if (!result.valid()) {
            throw new CentralAccessDeniedException("current Passport authority was not established: "
                    + result.status());
        }
    }

    /** Checks canonical decode, digest binding and full policy validity before using persisted content for authorization. */
    private PolicyRepositoryContent decodeCurrent(StoredPolicyRevision current) {
        try {
            PolicyRepositoryContent content = codec.decode(current.canonicalContent());
            if (!codec.sha256(content).equals(current.revision().contentSha256()) || !validator.validate(content).valid()) {
                signalIntegrityFailure("THEMIS_REPOSITORY_INTEGRITY_FAILURE");
                throw new IllegalStateException("authoritative repository content failed integrity validation");
            }
            return content;
        } catch (RuntimeException invalid) {
            signalIntegrityFailure("THEMIS_REPOSITORY_INTEGRITY_FAILURE");
            throw new IllegalStateException("authoritative repository content could not be verified", invalid);
        }
    }

    private static void requirePermit(GroupedAuthorisationDecision decision) {
        if (decision == null || decision.outcome() != DecisionOutcome.PERMIT) {
            throw new CentralAccessDeniedException("Themis did not permit the Central operation");
        }
    }

    /** Requires authoritative capture before returning a successful operation result. */
    private void requireAudit(String actorIdentity, String outcome, String context) {
        if (!capture(actorIdentity, outcome, context)) {
            signalIntegrityFailure("THEMIS_REPOSITORY_AUDIT_UNAVAILABLE");
            throw new CentralAccessDeniedException("mandatory audit capture was not confirmed");
        }
    }

    /** Converts downstream audit runtime failures to an explicit unconfirmed result for caller-controlled handling. */
    private boolean capture(String actorIdentity, String outcome, String context) {
        return capture(new Occurrence(UUID.randomUUID(), java.time.Instant.now(), actorIdentity, context, outcome));
    }

    private boolean capture(Occurrence occurrence) {
        try {
            return auditCapture.captureConfirmed(occurrence);
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private void signalIntegrityFailure(String reasonCode) {
        controlSignals.request(ControlSignal.HOLD_GLOBAL, reasonCode);
    }
}