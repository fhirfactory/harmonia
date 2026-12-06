/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.bootstrap;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignalSink;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.identity.IdentityVerificationException;
import net.fhirfactory.harmonia.themis.central.journal.JournalException;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.journal.OccurrenceJournal;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.bootstrap.datatypes.BootstrapAuthorizationResult;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapAuthority;
import net.fhirfactory.harmonia.themis.central.bootstrap.BootstrapRoleEligibilityUncertainException;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
/** Provisions the first operational Role assignment only through the restricted Bootstrap boundary. */
public final class BootstrapRoleEligibilityProvisioner {
    private final IdentityEvidenceVerifier identityVerifier;
    private final BootstrapAuthority bootstrapAuthority;
    private final JdbcIdentityRoleEligibility eligibility;
    private final PolicyRepositoryStore repositoryStore;
    private final PolicyRepositoryCodec repositoryCodec;
    private final PolicyValidator policyValidator;
    private final OccurrenceJournal journal;
    private final ControlSignalSink controlSignals;
    private final Clock clock;

    public BootstrapRoleEligibilityProvisioner(IdentityEvidenceVerifier identityVerifier,
                                               BootstrapAuthority bootstrapAuthority,
                                               JdbcIdentityRoleEligibility eligibility,
                                               PolicyRepositoryStore repositoryStore,
                                               PolicyRepositoryCodec repositoryCodec,
                                               PolicyValidator policyValidator,
                                               OccurrenceJournal journal,
                                               ControlSignalSink controlSignals,
                                               Clock clock) {
        this.identityVerifier = Objects.requireNonNull(identityVerifier, "identityVerifier");
        this.bootstrapAuthority = Objects.requireNonNull(bootstrapAuthority, "bootstrapAuthority");
        this.eligibility = Objects.requireNonNull(eligibility, "eligibility");
        this.repositoryStore = Objects.requireNonNull(repositoryStore, "repositoryStore");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
        this.journal = Objects.requireNonNull(journal, "journal");
        this.controlSignals = Objects.requireNonNull(controlSignals, "controlSignals");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Grants one Role to an independently authenticated identity while Bootstrap is still available. */
    public long provision(String bootstrapIdentityEvidence, String targetIdentityEvidence,
                          String roleId, AuthorisationRequest bootstrapRequest) {
        Objects.requireNonNull(bootstrapRequest, "bootstrapRequest");
        VerifiedIdentity bootstrapIdentity = authenticate(bootstrapIdentityEvidence);
        VerifiedIdentity targetIdentity = authenticate(targetIdentityEvidence);
        if (bootstrapIdentity.identityId().equals(targetIdentity.identityId())) {
            throw new CentralAccessDeniedException("Bootstrap identity cannot provision itself a Role");
        }
        StoredPolicyRevision stored = repositoryStore.current().orElseThrow(() ->
                new CentralAccessDeniedException("operational Role eligibility requires initial repository content"));
        PolicyRepositoryContent content;
        try {
            content = repositoryCodec.decode(stored.canonicalContent());
        } catch (RuntimeException invalid) {
            throw new CentralAccessDeniedException("repository content could not be verified for Role provisioning");
        }
        if (!repositoryCodec.sha256(content).equals(stored.revision().contentSha256())
                || !policyValidator.validate(content).valid() || !content.roles().containsKey(roleId)) {
            throw new CentralAccessDeniedException("target Role or repository authority is invalid");
        }
        BootstrapAuthorizationResult authorization = bootstrapAuthority.authorizeBootstrap(
                bootstrapIdentityEvidence, bootstrapRequest);
        if (!authorization.permits() || !bootstrapIdentity.identityId().equals(authorization.authorizedIdentityId())) {
            throw new CentralAccessDeniedException("restricted Bootstrap Role did not permit eligibility provisioning");
        }
        long epoch = eligibility.grantBootstrapRole(targetIdentity.identityId(), roleId,
                bootstrapIdentity.identityId());
        try {
            journal.append(new Occurrence(UUID.randomUUID(), clock.instant(),
                    bootstrapIdentity.identityId(), "BOOTSTRAP_ROLE_ELIGIBILITY:" + targetIdentity.identityId()
                            + ":" + roleId + ":request=" + bootstrapRequest.requestId(),
                    "ROLE_ELIGIBILITY_GRANTED_EPOCH_" + epoch));
        } catch (JournalException | RuntimeException unresolved) {
            signalHalt("THEMIS_BOOTSTRAP_ROLE_JOURNAL_UNAVAILABLE");
            throw new BootstrapRoleEligibilityUncertainException(targetIdentity.identityId(), roleId, epoch, unresolved);
        }
        return epoch;
    }

    private VerifiedIdentity authenticate(String evidence) {
        if (evidence == null || evidence.isBlank() || evidence.length() > 65_536) {
            throw new CentralAccessDeniedException("bootstrap or target identity evidence is missing or unbounded");
        }
        try {
            VerifiedIdentity identity = identityVerifier.verify(evidence);
            if (identity == null) {
                throw new CentralAccessDeniedException("identity evidence was not verified");
            }
            return identity;
        } catch (IdentityVerificationException failure) {
            throw new CentralAccessDeniedException("bootstrap or target identity evidence was not verified");
        }
    }

    private void signalHalt(String reasonCode) {
        try {
            controlSignals.request(ControlSignal.SYSTEM_HALT, reasonCode);
        } catch (RuntimeException ignored) {
            // The grant is committed but evidence is unresolved; callers still fail closed.
        }
    }
}