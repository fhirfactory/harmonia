/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.bootstrap.datatypes.BootstrapAuthorizationResult;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.repository.ConcurrentRevisionException;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.EligibilityConfirmationResult;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.central.repository.RepositoryCommitUncertainException;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * First-load API for establishing the initial repository under the independently restricted Bootstrap policy.
 * It validates a complete candidate, requires a Bootstrap permit and commits only at expected revision zero. An
 * exact matching durable operation can be reconciled without a second commit; completion still requires protected
 * occurrence evidence. A journal ambiguity remains explicit and the journal is not a substitute for Kleio capture.
 */
public final class ThemisBootstrapRepositoryLoader {
    private final BootstrapAuthority bootstrapAuthority;
    private final PolicyRepositoryStore repositoryStore;
    private final PolicyRepositoryCodec repositoryCodec;
    private final PolicyValidator policyValidator;
    private final OccurrenceJournal journal;
    private final MandatoryAuditCapture auditCapture;
    private final ControlSignalSink controlSignals;
    private final Clock clock;

    /**
     * Configures the Bootstrap decision boundary, authoritative repository, policy validation and protected evidence.
     *
     * @param bootstrapAuthority independently restricted authorization lifecycle
     * @param repositoryStore authoritative transactional repository store
     * @param repositoryCodec canonical content encoder and digest source
     * @param policyValidator complete content validator
     * @param journal protected occurrence journal
     * @param auditCapture existing authoritative acknowledgement boundary for release evidence
     * @param controlSignals external hold/halt request port
     * @param clock trusted timestamp source
     * @throws NullPointerException if a required dependency is absent
     */
    public ThemisBootstrapRepositoryLoader(BootstrapAuthority bootstrapAuthority,
                                           PolicyRepositoryStore repositoryStore,
                                           PolicyRepositoryCodec repositoryCodec,
                                           PolicyValidator policyValidator,
                                           OccurrenceJournal journal,
                                           MandatoryAuditCapture auditCapture,
                                           ControlSignalSink controlSignals,
                                           Clock clock) {
        this.bootstrapAuthority = Objects.requireNonNull(bootstrapAuthority, "bootstrapAuthority");
        this.repositoryStore = Objects.requireNonNull(repositoryStore, "repositoryStore");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
        this.journal = Objects.requireNonNull(journal, "journal");
        this.auditCapture = Objects.requireNonNull(auditCapture, "auditCapture");
        this.controlSignals = Objects.requireNonNull(controlSignals, "controlSignals");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Establishes the first full repository through restricted Bootstrap authority, with a compare against revision
     * zero, preserves the completion occurrence, and requires authoritative audit acknowledgement before recording
     * eligibility. A retry of the exact operation ID, content and actor reconciles the same committed revision.
     *
     * @param content full initial policy repository candidate
     * @param operationId stable idempotency identifier used to reconcile uncertain commit outcomes
     * @param bootstrapIdentityEvidence external evidence for a configured Bootstrap identity
     * @param request operation request evaluated by the Bootstrap Role
     * @return committed first repository revision
     * @throws IllegalArgumentException if the candidate is invalid
     * @throws IllegalStateException if an unrelated repository head exists or Bootstrap does not permit the request
     * @throws BootstrapOutcomeUncertainException if commit or required journalling is unresolved
     * @throws NullPointerException if operationId or request is absent
     */
    public RepositoryRevision loadInitial(PolicyRepositoryContent content, UUID operationId,
                                          String bootstrapIdentityEvidence,
                                          net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest request) {
        Objects.requireNonNull(operationId, "operationId");
        if (bootstrapAuthority.state() != net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState.BOOTSTRAP) {
            throw new IllegalStateException("initial repository loading is unavailable outside Bootstrap state");
        }
        PolicyValidationResult validation = policyValidator.validate(content);
        if (!validation.valid()) {
            throw new IllegalArgumentException("initial repository candidate is invalid: "
                    + validation.issues().getFirst().code());
        }
        byte[] canonicalContent = repositoryCodec.encode(content);
        String contentDigest = repositoryCodec.sha256(content);
        StoredPolicyRevision existing = repositoryStore.latestCommitted().orElse(null);
        if (existing != null && (!existing.operationId().equals(operationId)
                || existing.revision().number() != 1
                || !existing.revision().contentSha256().equals(contentDigest)
                || !java.util.Arrays.equals(existing.canonicalContent(), canonicalContent))) {
            throw new IllegalStateException("Bootstrap API load is available only for its exact uncertain operation");
        }
        BootstrapAuthorizationResult authorization = bootstrapAuthority.authorizeBootstrap(
                bootstrapIdentityEvidence, request);
        if (!authorization.permits()) {
            throw new IllegalStateException("restricted Bootstrap Role did not permit initial repository load: "
                    + authorization.failureCode());
        }
        if (existing != null && !existing.actorIdentity().equals(authorization.authorizedIdentityId())) {
            throw new IllegalStateException("Bootstrap retry identity differs from the committed operation actor");
        }
        Occurrence completedOccurrence = existing == null ? null : completionOccurrence(operationId, existing);
        boolean fromJournal = completedOccurrence != null;
        boolean alreadyEligible = existing != null && repositoryStore.current()
                .filter(current -> current.revision().equals(existing.revision())).isPresent();
        if (alreadyEligible) {
            if (completedOccurrence == null) {
                throw new BootstrapOutcomeUncertainException(operationId, existing.revision(),
                        new IllegalStateException("eligible Bootstrap revision has no protected completion occurrence"));
            }
            return existing.revision();
        }
        RepositoryRevision committed;
        if (existing != null) {
            committed = existing.revision();
        } else {
            try {
                committed = repositoryStore.commit(canonicalContent, contentDigest,
                        operationId, authorization.authorizedIdentityId(), 0);
            } catch (RepositoryCommitUncertainException | ConcurrentRevisionException unresolved) {
                signalHalt("THEMIS_BOOTSTRAP_LOAD_UNRESOLVED");
                throw new BootstrapOutcomeUncertainException(operationId, null, unresolved);
            }
        }
        if (completedOccurrence == null) {
            completedOccurrence = new Occurrence(operationId, clock.instant(), authorization.authorizedIdentityId(),
                    request.authorisationContextId(), (existing == null ? "INITIAL_REPOSITORY_LOAD_COMMITTED_"
                            : "INITIAL_REPOSITORY_LOAD_RECONCILED_") + committed.number());
            try {
                completedOccurrence = journal.appendForCapture(completedOccurrence);
            } catch (JournalException | RuntimeException unavailable) {
                signalHalt("THEMIS_BOOTSTRAP_COMPLETION_JOURNAL_UNAVAILABLE");
                throw new BootstrapOutcomeUncertainException(operationId, committed, unavailable);
            }
        }
        boolean auditConfirmed;
        try {
            auditConfirmed = fromJournal ? auditCapture.importConfirmed(completedOccurrence)
                    : auditCapture.captureConfirmed(completedOccurrence);
        } catch (RuntimeException unavailable) {
            auditConfirmed = false;
        }
        if (!auditConfirmed) {
            throw new BootstrapOutcomeUncertainException(operationId, committed,
                    new IllegalStateException("mandatory Bootstrap release evidence remains unconfirmed"));
        }
        try {
            EligibilityConfirmationResult result = repositoryStore.confirmEligibility(operationId, committed,
                    completedOccurrence.occurrenceId());
            if (result == null) {
                throw new IllegalStateException("repository store returned no eligibility result");
            }
        } catch (RuntimeException unresolved) {
            throw new BootstrapOutcomeUncertainException(operationId, committed, unresolved);
        }
        return committed;
    }

    private void signalHalt(String reasonCode) {
        try {
            controlSignals.request(ControlSignal.SYSTEM_HALT, reasonCode);
        } catch (RuntimeException ignored) {
            // The caller already receives an unresolved result and must remain fail-closed.
        }
    }

    private Occurrence completionOccurrence(UUID operationId, StoredPolicyRevision existing) {
        try {
            String committed = "INITIAL_REPOSITORY_LOAD_COMMITTED_" + existing.revision().number();
            String reconciled = "INITIAL_REPOSITORY_LOAD_RECONCILED_" + existing.revision().number();
            var matches = journal.replay().stream()
                    .filter(occurrence -> occurrence.occurrenceId().equals(operationId)).distinct().toList();
            if (matches.isEmpty()) {
                return null;
            }
            var completion = matches.getFirst();
            if (matches.size() != 1 || !completion.actorIdentity().equals(existing.actorIdentity())
                    || !(completion.outcomeCode().equals(committed) || completion.outcomeCode().equals(reconciled))) {
                throw new IllegalStateException("Inconsistent Bootstrap completion evidence");
            }
            return completion;
        } catch (JournalException | RuntimeException unavailable) {
            signalHalt("THEMIS_BOOTSTRAP_COMPLETION_JOURNAL_UNAVAILABLE");
            throw new BootstrapOutcomeUncertainException(operationId, existing.revision(), unavailable);
        }
    }
}