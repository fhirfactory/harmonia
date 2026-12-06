/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.bootstrap.datatypes.BootstrapAuthorizationResult;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.repository.ConcurrentRevisionException;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.RepositoryCommitUncertainException;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * First-load API for establishing the initial repository under the independently restricted Bootstrap policy.
 * It validates a complete candidate, requires a Bootstrap permit and commits only at expected revision zero,
 * then records a protected local occurrence. A commit or journal ambiguity triggers halt handling and remains
 * explicitly unresolved for operation-ID reconciliation; the journal is not a substitute for Kleio capture.
 */
public final class ThemisBootstrapRepositoryLoader {
    private final BootstrapAuthority bootstrapAuthority;
    private final PolicyRepositoryStore repositoryStore;
    private final PolicyRepositoryCodec repositoryCodec;
    private final PolicyValidator policyValidator;
    private final OccurrenceJournal journal;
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
     * @param controlSignals external hold/halt request port
     * @param clock trusted timestamp source
     * @throws NullPointerException if a required dependency is absent
     */
    public ThemisBootstrapRepositoryLoader(BootstrapAuthority bootstrapAuthority,
                                           PolicyRepositoryStore repositoryStore,
                                           PolicyRepositoryCodec repositoryCodec,
                                           PolicyValidator policyValidator,
                                           OccurrenceJournal journal,
                                           ControlSignalSink controlSignals,
                                           Clock clock) {
        this.bootstrapAuthority = Objects.requireNonNull(bootstrapAuthority, "bootstrapAuthority");
        this.repositoryStore = Objects.requireNonNull(repositoryStore, "repositoryStore");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
        this.journal = Objects.requireNonNull(journal, "journal");
        this.controlSignals = Objects.requireNonNull(controlSignals, "controlSignals");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Establishes the first full repository exactly once through restricted Bootstrap authority, with a compare
     * against revision zero and a journal append after commit. If the operation outcome cannot be confirmed, the
     * caller receives an exception containing its ID and any known committed revision for reconciliation.
     *
     * @param content full initial policy repository candidate
     * @param operationId stable idempotency identifier used to reconcile uncertain commit outcomes
     * @param bootstrapIdentityEvidence external evidence for a configured Bootstrap identity
     * @param request operation request evaluated by the Bootstrap Role
     * @return committed first repository revision
     * @throws IllegalArgumentException if the candidate is invalid
     * @throws IllegalStateException if a repository head already exists or Bootstrap does not permit the request
     * @throws BootstrapOutcomeUncertainException if commit or required journalling is unresolved
     * @throws NullPointerException if operationId or request is absent
     */
    public RepositoryRevision loadInitial(PolicyRepositoryContent content, UUID operationId,
                                          String bootstrapIdentityEvidence,
                                          net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest request) {
        Objects.requireNonNull(operationId, "operationId");
        PolicyValidationResult validation = policyValidator.validate(content);
        if (!validation.valid()) {
            throw new IllegalArgumentException("initial repository candidate is invalid: "
                    + validation.issues().getFirst().code());
        }
        if (repositoryStore.current().isPresent()) {
            throw new IllegalStateException("Bootstrap API load is available only before the repository head exists");
        }
        BootstrapAuthorizationResult authorization = bootstrapAuthority.authorizeBootstrap(
                bootstrapIdentityEvidence, request);
        if (!authorization.permits()) {
            throw new IllegalStateException("restricted Bootstrap Role did not permit initial repository load: "
                    + authorization.failureCode());
        }
        RepositoryRevision committed;
        try {
            byte[] canonicalContent = repositoryCodec.encode(content);
            committed = repositoryStore.commit(canonicalContent, repositoryCodec.sha256(content),
                    operationId, authorization.authorizedIdentityId(), 0);
        } catch (RepositoryCommitUncertainException | ConcurrentRevisionException unresolved) {
            signalHalt("THEMIS_BOOTSTRAP_LOAD_UNRESOLVED");
            throw new BootstrapOutcomeUncertainException(operationId, null, unresolved);
        }
        try {
            journal.append(new Occurrence(operationId, clock.instant(), authorization.authorizedIdentityId(),
                    request.authorisationContextId(), "INITIAL_REPOSITORY_LOAD_COMMITTED_" + committed.number()));
        } catch (JournalException | RuntimeException unavailable) {
            signalHalt("THEMIS_BOOTSTRAP_COMPLETION_JOURNAL_UNAVAILABLE");
            throw new BootstrapOutcomeUncertainException(operationId, committed, unavailable);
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
}