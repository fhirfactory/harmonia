/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.eligibility;

import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.journal.Occurrence;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.RepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.central.repository.valuesets.RepositoryOperation;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.datatypes.PassportVerificationResult;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * Applies Themis-authorized identity-to-Role changes against the current verified repository and advances the
 * Passport authority epoch transactionally with each durable assignment mutation. A valid administrator Passport,
 * explicit policy permit and confirmed mandatory audit capture are required; failure before mutation withholds the
 * change, while unconfirmed completion audit is reported with the resulting epoch for reconciliation.
 */
public final class IdentityRoleAssignmentService {
    private final JdbcIdentityRoleEligibility assignments;
    private final PolicyRepositoryStore repositoryStore;
    private final PolicyRepositoryCodec repositoryCodec;
    private final PolicyValidator policyValidator;
    private final PassportVerifier passportVerifier;
    private final RepositoryOperationAuthorizer operationAuthorizer;
    private final MandatoryAuditCapture auditCapture;
    private final ControlSignalSink controlSignals;
    private final Clock clock;
    private final CentralOperationalGate operationalGate;

    /**
     * Configures current-role validation, Passport verification, policy authorization and mandatory audit/control
     * boundaries for authorized eligibility changes.
     *
     * @param assignments Central JDBC eligibility and epoch ledger
     * @param repositoryStore authoritative current policy repository
     * @param repositoryCodec codec for stored canonical policy content
     * @param policyValidator whole-repository policy validator
     * @param passportVerifier trusted Passport and currency verifier
     * @param operationAuthorizer shared policy gate for the selected management operation
     * @param auditCapture authoritative Kleio capture boundary
     * @param controlSignals hold request port used when audit is unresolved
     * @param clock trusted timestamp source for submitted occurrence evidence
     * @throws NullPointerException if a required dependency is absent
     */
    public IdentityRoleAssignmentService(JdbcIdentityRoleEligibility assignments,
                                         PolicyRepositoryStore repositoryStore,
                                         PolicyRepositoryCodec repositoryCodec,
                                         PolicyValidator policyValidator,
                                         PassportVerifier passportVerifier,
                                         RepositoryOperationAuthorizer operationAuthorizer,
                                         MandatoryAuditCapture auditCapture,
                                         ControlSignalSink controlSignals,
                                         Clock clock) {
        this(assignments, repositoryStore, repositoryCodec, policyValidator, passportVerifier, operationAuthorizer,
                auditCapture, controlSignals, clock, null);
    }

    /**
     * Configures the same Role lifecycle service with a production readiness guard.
     *
     * @param assignments Central JDBC eligibility and epoch ledger
     * @param repositoryStore authoritative current policy repository
     * @param repositoryCodec codec for stored canonical policy content
     * @param policyValidator whole-repository policy validator
     * @param passportVerifier trusted Passport and currency verifier
     * @param operationAuthorizer shared policy gate for the selected management operation
     * @param auditCapture authoritative Kleio capture boundary
     * @param controlSignals hold request port used when audit is unresolved
     * @param clock trusted timestamp source for submitted occurrence evidence
     * @param operationalGate Central readiness prerequisite for production mutation
     */
    public IdentityRoleAssignmentService(JdbcIdentityRoleEligibility assignments,
                                         PolicyRepositoryStore repositoryStore,
                                         PolicyRepositoryCodec repositoryCodec,
                                         PolicyValidator policyValidator,
                                         PassportVerifier passportVerifier,
                                         RepositoryOperationAuthorizer operationAuthorizer,
                                         MandatoryAuditCapture auditCapture,
                                         ControlSignalSink controlSignals,
                                         Clock clock,
                                         CentralOperationalGate operationalGate) {
        this.assignments = Objects.requireNonNull(assignments, "assignments");
        this.repositoryStore = Objects.requireNonNull(repositoryStore, "repositoryStore");
        this.repositoryCodec = Objects.requireNonNull(repositoryCodec, "repositoryCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
        this.passportVerifier = Objects.requireNonNull(passportVerifier, "passportVerifier");
        this.operationAuthorizer = Objects.requireNonNull(operationAuthorizer, "operationAuthorizer");
        this.auditCapture = Objects.requireNonNull(auditCapture, "auditCapture");
        this.controlSignals = Objects.requireNonNull(controlSignals, "controlSignals");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.operationalGate = operationalGate;
    }

    /**
     * Grants an existing Role to another identity only after current administrator authority and required audit
     * capture succeed; the durable grant advances the common Passport authority epoch.
     *
     * @param administrator signed administrator Passport
     * @param targetIdentityId provider-qualified identity key receiving eligibility
     * @param roleId existing Role in the current valid repository
     * @return resulting authority epoch, unchanged if eligibility was already present
     * @throws CentralAccessDeniedException if identity, Role, repository, authorization or pre-change audit fails
     * @throws RoleAssignmentAuditUnconfirmedException if the change committed but completion audit is unconfirmed
     */
    public long grant(SignedPassport administrator, String targetIdentityId, String roleId) {
        return apply(administrator, targetIdentityId, roleId, RepositoryOperation.ROLE_ASSIGN, null);
    }

    /**
     * Withdraws an existing Role after current administrator authority and pre-change audit confirmation, recording
     * a bounded reason and advancing the shared Passport epoch when an active assignment is removed.
     *
     * @param administrator signed administrator Passport
     * @param targetIdentityId provider-qualified identity key losing eligibility
     * @param roleId existing Role in the current valid repository
     * @param reasonCode bounded non-sensitive reason identifier for the withdrawal
     * @return resulting authority epoch, unchanged if no active assignment existed
     * @throws IllegalArgumentException if the reason code is malformed
     * @throws CentralAccessDeniedException if authorization or mandatory pre-change audit fails
     * @throws RoleAssignmentAuditUnconfirmedException if withdrawal committed but completion audit is unconfirmed
     */
    public long withdraw(SignedPassport administrator, String targetIdentityId, String roleId,
                         String reasonCode) {
        if (reasonCode == null || !reasonCode.matches("[A-Z0-9_]{1,64}")) {
            throw new IllegalArgumentException("reasonCode has an invalid format");
        }
        return apply(administrator, targetIdentityId, roleId, RepositoryOperation.ROLE_REVOKE, reasonCode);
    }

    private long apply(SignedPassport signedAdministrator, String targetIdentityId, String roleId,
                       RepositoryOperation operation, String reasonCode) {
        if (operationalGate != null && !operationalGate.permitsNormalOperation()) {
            throw new CentralAccessDeniedException("Central readiness does not permit Role assignment operations");
        }
        if (targetIdentityId == null || !targetIdentityId.matches("oidc:[0-9a-f]{64}")) {
            throw new IllegalArgumentException("targetIdentityId must be a provider-qualified SHA-256 identifier");
        }
        PassportVerificationResult verified = passportVerifier.verify(signedAdministrator);
        if (!verified.valid()) {
            throw new CentralAccessDeniedException("Role assignment requires a current administrator Passport");
        }
        var administrator = verified.verifiedPassport().orElseThrow();
        if (administrator.identityId().equals(targetIdentityId)) {
            throw new CentralAccessDeniedException("self-assignment and self-withdrawal are not permitted here");
        }
        StoredPolicyRevision stored = repositoryStore.current().orElseThrow(() ->
                new CentralAccessDeniedException("Role assignment requires an established repository"));
        PolicyRepositoryContent content;
        try {
            content = repositoryCodec.decode(stored.canonicalContent());
        } catch (RuntimeException invalid) {
            throw new CentralAccessDeniedException("current repository policy could not be verified");
        }
        if (!repositoryCodec.sha256(content).equals(stored.revision().contentSha256())
                || !policyValidator.validate(content).valid() || !content.roles().containsKey(roleId)) {
            throw new CentralAccessDeniedException("current Role or repository authority is invalid");
        }
        GroupedAuthorisationDecision decision = operationAuthorizer.authorize(administrator, operation,
                content, stored.revision());
        if (decision == null || decision.outcome() != DecisionOutcome.PERMIT) {
            throw new CentralAccessDeniedException("Themis did not permit the Role assignment operation");
        }
        String context = (operation == RepositoryOperation.ROLE_ASSIGN ? "ROLE_ASSIGNMENT" : "ROLE_WITHDRAWAL")
                + ":" + targetIdentityId + ":" + roleId;
        String requestedOutcome = operation == RepositoryOperation.ROLE_ASSIGN
                ? "ROLE_ASSIGNMENT_REQUESTED" : "ROLE_WITHDRAWAL_REQUESTED";
        if (!capture(administrator.identityId(), context, requestedOutcome)) {
            hold("THEMIS_ROLE_ASSIGNMENT_AUDIT_UNAVAILABLE");
            throw new CentralAccessDeniedException("mandatory audit capture was not confirmed");
        }
        long epoch = operation == RepositoryOperation.ROLE_ASSIGN
                ? assignments.grantAuthorized(targetIdentityId, roleId, administrator.identityId())
                : assignments.withdrawAuthorized(targetIdentityId, roleId, administrator.identityId(), reasonCode);
        String completedOutcome = operation == RepositoryOperation.ROLE_ASSIGN
                ? "ROLE_ASSIGNMENT_COMMITTED" : "ROLE_WITHDRAWAL_COMMITTED";
        if (!capture(administrator.identityId(), context, completedOutcome)) {
            hold("THEMIS_ROLE_ASSIGNMENT_RESULT_AUDIT_UNAVAILABLE");
            throw new RoleAssignmentAuditUnconfirmedException(epoch);
        }
        return epoch;
    }

    private boolean capture(String actorIdentity, String context, String outcome) {
        try {
            return auditCapture.captureConfirmed(new Occurrence(UUID.randomUUID(), clock.instant(),
                    actorIdentity, context, outcome));
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private void hold(String reasonCode) {
        try {
            controlSignals.request(ControlSignal.HOLD_GLOBAL, reasonCode);
        } catch (RuntimeException ignored) {
            // Permission has already been withheld locally; the caller must remain fail-closed.
        }
    }
}