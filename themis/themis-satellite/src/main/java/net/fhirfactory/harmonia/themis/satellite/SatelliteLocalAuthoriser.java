/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.satellite;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.core.passport.datatypes.PassportVerificationResult;
import net.fhirfactory.harmonia.themis.core.passport.valuesets.PassportVerificationStatus;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;

import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
/** Local PEP/PDP bridge; no decision path contacts Central. */
public final class SatelliteLocalAuthoriser implements LocalAuthoriser {
    private final SatelliteAuthorityState authorityState;
    private final PassportVerifier passportVerifier;
    private final PolicyAdjudicator adjudicator;
    private final Clock clock;

    public SatelliteLocalAuthoriser(SatelliteAuthorityState authorityState, PassportVerifier passportVerifier,
                                   PolicyAdjudicator adjudicator, Clock clock) {
        this.authorityState = Objects.requireNonNull(authorityState, "authorityState");
        this.passportVerifier = Objects.requireNonNull(passportVerifier, "passportVerifier");
        this.adjudicator = Objects.requireNonNull(adjudicator, "adjudicator");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public GroupedAuthorisationDecision authorise(SignedPassport signedPassport, AuthorisationRequest request) {
        AuthorityState state = authorityState.state();
        if (state == AuthorityState.UNREGISTERED) {
            return failure(request, DecisionOutcome.NOT_REGISTERED, ReasonCode.UNREGISTERED_CONTEXT, null);
        }
        if (state != AuthorityState.OPERATIONAL) {
            return failure(request, DecisionOutcome.INDETERMINATE, ReasonCode.AUTHORITY_UNAVAILABLE,
                    authorityState.activeRevision());
        }
        PassportVerificationResult verified = passportVerifier.verify(signedPassport);
        if (!verified.valid()) {
            DecisionOutcome outcome = verified.status() == PassportVerificationStatus.AUTHORITY_UNAVAILABLE
                    ? DecisionOutcome.INDETERMINATE : DecisionOutcome.DENY;
            ReasonCode reason = mapPassportStatus(verified.status());
            return failure(request, outcome, reason, authorityState.activeRevision());
        }
        var localAuthority = authorityState.activeAuthority();
        if (localAuthority.isEmpty()) {
            return failure(request, DecisionOutcome.INDETERMINATE, ReasonCode.AUTHORITY_UNAVAILABLE,
                    authorityState.activeRevision());
        }
        try {
            return adjudicator.adjudicate(localAuthority.get().content(), localAuthority.get().revision(),
                    verified.verifiedPassport().orElseThrow().selectedRoleId(), request);
        } catch (RuntimeException unavailable) {
            return failure(request, DecisionOutcome.INDETERMINATE, ReasonCode.AUTHORITY_UNAVAILABLE,
                    localAuthority.get().revision());
        }
    }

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