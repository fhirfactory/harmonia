/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import java.time.Clock;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.bootstrap.datatypes.BootstrapAuthorizationResult;
import net.fhirfactory.harmonia.themis.central.bootstrap.valuesets.BootstrapState;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * Restricted Bootstrap and Recovery authority backed by independently configured identities and an immutable
 * bootstrap policy. Its atomic lifecycle prevents Bootstrap evaluation during normal OPERATIONAL state, requires
 * operational processing to be withheld before recovery, and fails closed if policy, identity, durable occurrence
 * capture or separately owned permission cannot be established. The local occurrence journal is custody evidence,
 * not a substitute for Kleio capture.
 */
public final class BootstrapAuthority {
    private final IdentityEvidenceVerifier identityVerifier;
    private final Set<String> deploymentEligibleIdentityIds;
    private final PolicyRepositoryContent bootstrapPolicy;
    private final String bootstrapRoleId;
    private final RepositoryRevision bootstrapRevision;
    private final PolicyAdjudicator adjudicator;
    private final PolicyRepositoryStore repositoryStore;
    private final PolicyRepositoryCodec repositoryCodec;
    private final PolicyValidator policyValidator;
    private final OccurrenceJournal journal;
    private final ControlSignalSink controlSignals;
    private final ProcessingPermissionSource processingPermission;
    private final Clock clock;
    private final AtomicReference<BootstrapState> state = new AtomicReference<>(BootstrapState.BOOTSTRAP);

    /**
     * Establishes the deployment bootstrap trust set, restricted policy and operational dependencies at startup.
     * The policy and selected Role are validated once and pinned to a deterministic local revision.
     *
     * @param identityVerifier provider-independent authentication verifier
     * @param deploymentEligibleIdentityIds explicitly configured bootstrap identities
     * @param bootstrapPolicy immutable restricted policy content
     * @param bootstrapRoleId the dedicated Bootstrap Role in that policy
     * @param adjudicator shared policy decision point
     * @param repositoryStore authoritative operational repository reader
     * @param repositoryCodec canonical repository representation codec
     * @param policyValidator complete repository validator
     * @param journal protected occurrence journal
     * @param controlSignals external hold/halt request boundary
     * @param processingPermission separately governed permission source
     * @param clock trusted timestamp source
     * @throws NullPointerException if a required dependency is absent
     * @throws IllegalArgumentException if no deployment identity is configured or the bootstrap policy/Role is invalid
     */
    public BootstrapAuthority(IdentityEvidenceVerifier identityVerifier,
                              Set<String> deploymentEligibleIdentityIds,
                              PolicyRepositoryContent bootstrapPolicy,
                              String bootstrapRoleId,
                              PolicyAdjudicator adjudicator,
                              PolicyRepositoryStore repositoryStore,
                              PolicyRepositoryCodec repositoryCodec,
                              PolicyValidator policyValidator,
                              OccurrenceJournal journal,
                              ControlSignalSink controlSignals,
                              ProcessingPermissionSource processingPermission,
                              Clock clock) {
        this.identityVerifier = Objects.requireNonNull(identityVerifier, "identityVerifier");
        this.deploymentEligibleIdentityIds = Set.copyOf(
                Objects.requireNonNull(deploymentEligibleIdentityIds, "deploymentEligibleIdentityIds"));
        if (this.deploymentEligibleIdentityIds.isEmpty()) {
            throw new IllegalArgumentException("deployment bootstrap identities must be explicitly configured");
        }
        this.bootstrapPolicy = Objects.requireNonNull(bootstrapPolicy, "bootstrapPolicy");
        this.bootstrapRoleId = requireText(bootstrapRoleId, "bootstrapRoleId");
        this.adjudicator = Objects.requireNonNull(adjudicator, "adjudicator");
        this.repositoryStore = Objects.requireNonNull(repositoryStore, "repositoryStore");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
        this.journal = Objects.requireNonNull(journal, "journal");
        this.controlSignals = Objects.requireNonNull(controlSignals, "controlSignals");
        this.processingPermission = Objects.requireNonNull(processingPermission, "processingPermission");
        this.clock = Objects.requireNonNull(clock, "clock");
        PolicyValidationResult validation = policyValidator.validate(bootstrapPolicy);
        if (!validation.valid() || !bootstrapPolicy.roles().containsKey(bootstrapRoleId)
                || !bootstrapPolicy.roleRetrievalScopes().isEmpty()) {
            throw new IllegalArgumentException("restricted bootstrap policy or Role is invalid");
        }
        this.bootstrapRevision = new RepositoryRevision(1, repositoryCodec.sha256(bootstrapPolicy));
    }

    /**
     * Authenticates the configured bootstrap identity, evaluates its restricted Role and journals the result only
     * while initial Bootstrap is active; a successful policy result without durable occurrence evidence is not permit.
     *
     * @param identityEvidence external evidence for the configured bootstrap identity
     * @param request restricted operation request
     * @return explicit decision and whether the occurrence was durably recorded
     */
    public BootstrapAuthorizationResult authorizeBootstrap(String identityEvidence, AuthorisationRequest request) {
        if (state.get() != BootstrapState.BOOTSTRAP) {
            return failure("BOOTSTRAP_UNAVAILABLE");
        }
        return evaluateAndRecord(identityEvidence, request);
    }

    /**
     * Begins recovery only from OPERATIONAL state when the separate processing-permission source confirms a hold and
     * the Bootstrap Role permits the request; an atomic compare-and-set prevents concurrent lifecycle entry.
     *
     * @param identityEvidence external evidence for a configured bootstrap identity
     * @param request governed recovery-entry operation request
     * @return decision, identity and occurrence-evidence status; non-permit results leave the state unchanged
     */
    public BootstrapAuthorizationResult beginRecovery(String identityEvidence, AuthorisationRequest request) {
        if (state.get() != BootstrapState.OPERATIONAL || processingMayContinue()
                || !essentialProcessingMayContinue()) {
            return failure("RECOVERY_NOT_AUTHORISED");
        }
        BootstrapAuthorizationResult result = evaluateAndRecord(identityEvidence, request);
        if (!result.permits()) {
            return result;
        }
        if (!state.compareAndSet(BootstrapState.OPERATIONAL, BootstrapState.RECOVERY)) {
            return failure("LIFECYCLE_STATE_CHANGED");
        }
        return result;
    }

    /**
     * Evaluates restricted recovery operations only while RECOVERY remains active and normal processing is withheld.
     *
     * @param identityEvidence external evidence for a configured bootstrap identity
     * @param request governed recovery operation request
     * @return explicit Bootstrap decision and durable occurrence status
     */
    public BootstrapAuthorizationResult authorizeRecovery(String identityEvidence, AuthorisationRequest request) {
        if (state.get() != BootstrapState.RECOVERY || processingMayContinue()
                || !essentialProcessingMayContinue()) {
            return failure("RECOVERY_NOT_ACTIVE");
        }
        return evaluateAndRecord(identityEvidence, request);
    }

    /** Disables Bootstrap authority after the durable repository and essential operating permission are re-established. */
    public void completeBootstrap() {
        verifyOperationalRepository();
        if (!state.compareAndSet(BootstrapState.BOOTSTRAP, BootstrapState.OPERATIONAL)) {
            throw new IllegalStateException("Bootstrap completion is not valid in the current lifecycle state");
        }
    }

    /** Leaves recovery only after current repository integrity and essential permission are restored. */
    public void completeRecovery() {
        verifyOperationalRepository();
        if (!state.compareAndSet(BootstrapState.RECOVERY, BootstrapState.OPERATIONAL)) {
            throw new IllegalStateException("Recovery completion is not valid in the current lifecycle state");
        }
    }

    /** Withholds normal operation after an unrecoverable authority-integrity failure. */
    public void withhold() {
        state.set(BootstrapState.WITHHELD);
        signalSystemHalt("THEMIS_AUTHORITY_WITHHELD");
    }

    /**
     * Returns the current atomic lifecycle state for operational gating and diagnostics.
     *
     * @return current Bootstrap, Recovery, Operational or Withheld state
     */
    public BootstrapState state() {
        return state.get();
    }

    private BootstrapAuthorizationResult evaluateAndRecord(String identityEvidence, AuthorisationRequest request) {
        VerifiedIdentity identity;
        try {
            identity = identityVerifier.verify(identityEvidence);
        } catch (IdentityVerificationException | RuntimeException invalid) {
            return failure("IDENTITY_UNVERIFIED");
        }
        if (identity == null) {
            return failure("IDENTITY_UNVERIFIED");
        }
        if (!deploymentEligibleIdentityIds.contains(identity.identityId())) {
            return failure("IDENTITY_NOT_BOOTSTRAP_ELIGIBLE");
        }
        GroupedAuthorisationDecision decision = adjudicator.adjudicate(bootstrapPolicy, bootstrapRevision,
                bootstrapRoleId, request);
        UUID occurrenceId = request == null ? UUID.randomUUID() : request.requestId();
        String context = request == null ? "bootstrap.unknown" : request.authorisationContextId();
        String outcome = decision.outcome().name() + "_" + decision.reason().name();
        try {
            journal.append(new Occurrence(occurrenceId, clock.instant(), identity.identityId(), context, outcome));
            return new BootstrapAuthorizationResult(decision, true, null, identity.identityId());
        } catch (JournalException | RuntimeException unavailable) {
            signalSystemHalt("THEMIS_OCCURRENCE_JOURNAL_UNAVAILABLE");
            return new BootstrapAuthorizationResult(decision, false, "JOURNAL_UNAVAILABLE", identity.identityId());
        }
    }

    private void verifyOperationalRepository() {
        if (!essentialProcessingMayContinue()) {
            throw new IllegalStateException("separately owned essential permission is not established");
        }
        StoredPolicyRevision stored = repositoryStore.current().orElseThrow(() ->
                new IllegalStateException("authoritative repository is not established"));
        PolicyRepositoryContent current;
        try {
            current = repositoryCodec.decode(stored.canonicalContent());
        } catch (RuntimeException invalid) {
            throw new IllegalStateException("authoritative repository content could not be verified", invalid);
        }
        if (!repositoryCodec.sha256(current).equals(stored.revision().contentSha256())
                || !policyValidator.validate(current).valid()) {
            throw new IllegalStateException("authoritative repository integrity or policy validity failed");
        }
    }

    private boolean processingMayContinue() {
        try {
            return processingPermission.mayProcess();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private boolean essentialProcessingMayContinue() {
        try {
            return processingPermission.mayProcessEssential();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private void signalSystemHalt(String reasonCode) {
        state.set(BootstrapState.WITHHELD);
        try {
            controlSignals.request(ControlSignal.SYSTEM_HALT, reasonCode);
        } catch (RuntimeException ignored) {
            // The local state remains withheld even when the external signal cannot be delivered.
        }
    }

    private static BootstrapAuthorizationResult failure(String code) {
        return new BootstrapAuthorizationResult(null, false, code, null);
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}