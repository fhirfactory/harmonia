/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.ScopedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.authorisation.ScopedLocalAuthoriser;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.datatypes.PassportVerificationResult;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
/**
 * Satellite-local PEP/PDP bridge that gates each operation on registered Operational state, valid signed Passport,
 * and the atomically activated full repository. It invokes the shared Core adjudicator without contacting Central;
 * missing state, verifier failures or runtime authority uncertainty become explicit non-permit decisions.
 */
public final class SatelliteLocalAuthoriser implements ScopedLocalAuthoriser {
    private final SatelliteAuthorityState authorityState;
    private final PassportVerifier passportVerifier;
    private final PolicyAdjudicator adjudicator;
    private final Clock clock;

    /**
     * Binds the local decision path to the atomic authority state, trust verifier, shared policy engine and clock.
     *
     * @param authorityState Satellite registration, currency and active repository state
     * @param passportVerifier trusted signature, validity and local currency verifier
     * @param adjudicator shared deterministic Themis policy decision point
     * @param clock trusted timestamp source for all local outcome records
     * @throws NullPointerException if a required dependency is absent
     */
    public SatelliteLocalAuthoriser(SatelliteAuthorityState authorityState, PassportVerifier passportVerifier,
                                   PolicyAdjudicator adjudicator, Clock clock) {
        this.authorityState = Objects.requireNonNull(authorityState, "authorityState");
        this.passportVerifier = Objects.requireNonNull(passportVerifier, "passportVerifier");
        this.adjudicator = Objects.requireNonNull(adjudicator, "adjudicator");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Returns NOT_REGISTERED before registration, INDETERMINATE unless authority is operational, and otherwise
     * verifies the Passport and adjudicates locally against one captured active policy/revision pair.
     *
     * @param signedPassport signed Passport evidence to verify
     * @param request grouped request to validate and evaluate
     * @return complete grouped decision; every uncertainty or non-permit result is retained explicitly
     */
    @Override
    public GroupedAuthorisationDecision authorise(SignedPassport signedPassport, AuthorisationRequest request) {
        return evaluate(signedPassport, request, false).decision();
    }

    @Override
    public ScopedAuthorisationDecision authoriseWithRetrievalScope(
            SignedPassport signedPassport, AuthorisationRequest request) {
        return evaluate(signedPassport, request, true);
    }

    /**
     * Applies lifecycle and Passport gates, captures one active authority pair, and evaluates both the decision and
     * root-Role scope from that same immutable repository revision. When Retrieval specifically requires scope, a
     * permitted policy decision with no Role scope is converted to an explicit denial; ordinary unscoped
     * authorisation continues to use the same policy decision without changing its lifecycle semantics.
     */
    private ScopedAuthorisationDecision evaluate(
            SignedPassport signedPassport, AuthorisationRequest request, boolean requireRetrievalScope) {
        AuthorityState state = authorityState.state();
        if (state == AuthorityState.UNREGISTERED) {
            return noScope(failure(request, DecisionOutcome.NOT_REGISTERED, ReasonCode.UNREGISTERED_CONTEXT, null));
        }
        if (state != AuthorityState.OPERATIONAL) {
            return noScope(failure(request, DecisionOutcome.INDETERMINATE, ReasonCode.AUTHORITY_UNAVAILABLE,
                    authorityState.activeRevision()));
        }
        PassportVerificationResult verified = passportVerifier.verify(signedPassport);
        if (!verified.valid()) {
            DecisionOutcome outcome = verified.status() == PassportVerificationStatus.AUTHORITY_UNAVAILABLE
                    ? DecisionOutcome.INDETERMINATE : DecisionOutcome.DENY;
            ReasonCode reason = mapPassportStatus(verified.status());
            return noScope(failure(request, outcome, reason, authorityState.activeRevision()));
        }
        var localAuthority = authorityState.activeAuthority();
        if (localAuthority.isEmpty()) {
            return noScope(failure(request, DecisionOutcome.INDETERMINATE, ReasonCode.AUTHORITY_UNAVAILABLE,
                    authorityState.activeRevision()));
        }
        try {
            String selectedRoleId = verified.verifiedPassport().orElseThrow().selectedRoleId();
            var decision = adjudicator.adjudicate(localAuthority.get().content(), localAuthority.get().revision(),
                    selectedRoleId, request);
            RoleRetrievalScope scope = localAuthority.get().content().roleRetrievalScopes().get(selectedRoleId);
            if (decision.permits() && scope == null && requireRetrievalScope) {
                return noScope(denyMissingScope(decision));
            }
            return new ScopedAuthorisationDecision(decision,
                    decision.permits() ? java.util.Optional.ofNullable(scope) : java.util.Optional.empty());
        } catch (RuntimeException unavailable) {
            return noScope(failure(request, DecisionOutcome.INDETERMINATE, ReasonCode.AUTHORITY_UNAVAILABLE,
                    localAuthority.get().revision()));
        }
    }

    /** Returns the supplied non-permit decision without attaching data-selection authority. */
    private ScopedAuthorisationDecision noScope(GroupedAuthorisationDecision decision) {
        return new ScopedAuthorisationDecision(decision, java.util.Optional.empty());
    }

    /** Converts a nominal permit lacking its required Role boundary into a safe, auditable denial. */
    private GroupedAuthorisationDecision denyMissingScope(GroupedAuthorisationDecision permitted) {
        Instant decidedAt = clock.instant();
        List<AuthorisationDecision> itemDecisions = permitted.itemDecisions().stream()
                .map(item -> new AuthorisationDecision(DecisionOutcome.DENY,
                        ReasonCode.NO_ROLE_RETRIEVAL_SCOPE, permitted.repositoryRevision(),
                        permitted.selectedRoleId(), decidedAt))
                .toList();
        return new GroupedAuthorisationDecision(permitted.requestId(), DecisionOutcome.DENY,
                ReasonCode.NO_ROLE_RETRIEVAL_SCOPE, itemDecisions, permitted.repositoryRevision(),
                permitted.selectedRoleId(), decidedAt);
    }

    /** Creates consistent safe per-item and aggregate failure values without retaining request facts. */
    private GroupedAuthorisationDecision failure(AuthorisationRequest request, DecisionOutcome outcome,
                                                 ReasonCode reason, RepositoryRevision revision) {
        Instant now = clock.instant();
        UUID requestId = request == null ? UUID.randomUUID() : request.requestId();
        List<AuthorisationDecision> itemDecisions = request == null ? List.of()
                : request.items().stream().map(item ->
                        new AuthorisationDecision(outcome, reason, revision, null, now)).toList();
        return new GroupedAuthorisationDecision(requestId, outcome, reason, itemDecisions,
                revision, null, now);
    }

    /** Maps verifier outcomes into the bounded decision vocabulary without exposing cryptographic details. */
    private static ReasonCode mapPassportStatus(PassportVerificationStatus status) {
        return switch (status) {
            case EXPIRED -> ReasonCode.EXPIRED_PASSPORT;
            case REVOKED -> ReasonCode.REVOKED_PASSPORT;
            case STALE -> ReasonCode.STALE_REPOSITORY;
            case AUTHORITY_UNAVAILABLE -> ReasonCode.AUTHORITY_UNAVAILABLE;
            case VALID -> ReasonCode.PERMITTED;
            case MALFORMED, UNKNOWN_KEY, INVALID_SIGNATURE, NOT_YET_VALID -> ReasonCode.INVALID_PASSPORT;
        };
    }
}