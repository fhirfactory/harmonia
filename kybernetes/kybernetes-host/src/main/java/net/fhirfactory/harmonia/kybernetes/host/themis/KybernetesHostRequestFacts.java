/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.themis;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogue;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.themis.api.facts.AuthorisationContextFactsSource;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;

/**
 * Host-owned trusted request-context facts for Kybernetes operation contexts.
 *
 * <p><b>Responsibility.</b> Themis requires the host boundary, not the caller, to establish the time and location
 * at which a governed operation is requested. Kybernetes builds every request itself (see
 * {@link KybernetesOperationCatalogue#request}) using the host clock and the fixed Kybernetes host location, so the
 * facts this source can vouch for are exactly: "the request time is the host's current time within a small bound"
 * and "the location is the Kybernetes host location".</p>
 *
 * <p><b>Failure behaviour.</b> This class never upgrades doubt to permission. A missing instant, a location other
 * than the host location, or an instant outside the configured skew bound (for example, a replayed or long-delayed
 * request object) yields {@link FactsStatus#INVALID}. Themis then refuses the request; this class makes no policy
 * decision itself and does not duplicate adjudication. Matching of concept and function against the registered
 * context remains the responsibility of Themis's {@code RegisteredRequestContextFactsProvider}.</p>
 */
public final class KybernetesHostRequestFacts implements AuthorisationContextFactsSource {
    private final Clock clock;
    private final Duration maximumRequestAge;

    /**
     * Binds host-selected time and the maximum accepted request age.
     *
     * @param clock trusted host clock, the same clock used to stamp Kybernetes requests
     * @param maximumRequestAge positive bound on the distance between the request instant and host time
     * @throws NullPointerException if either argument is absent
     * @throws IllegalArgumentException if the bound is zero or negative
     */
    public KybernetesHostRequestFacts(Clock clock, Duration maximumRequestAge) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.maximumRequestAge = Objects.requireNonNull(maximumRequestAge, "maximumRequestAge");
        if (maximumRequestAge.isZero() || maximumRequestAge.isNegative()) {
            throw new IllegalArgumentException("maximumRequestAge must be positive");
        }
    }

    /**
     * Verifies the request's time and location against host facts and echoes only the values the host can vouch for.
     *
     * @param registeredContextId host-registered Kybernetes context identifier
     * @param request request item constructed by the Kybernetes host
     * @return VERIFIED facts for a fresh request at the Kybernetes location; INVALID otherwise
     * Null inputs are reported as {@link FactsStatus#INVALID}, not thrown.
     */
    @Override
    public RequestContextFacts resolve(String registeredContextId, AuthorisationRequestItem request) {
        if (registeredContextId == null || request == null) {
            return invalid();
        }
        boolean signal = "kybernetes.themis-integrity.report".equals(registeredContextId);
        if (signal != net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer.reporting(request)) {
            return invalid();
        }
        Instant requested = request.associatedInstant();
        if (requested == null || !KybernetesOperationCatalogue.hostLocation().equals(request.associatedLocation())) {
            return invalid();
        }
        Duration distance = Duration.between(requested, clock.instant()).abs();
        if (distance.compareTo(maximumRequestAge) > 0) {
            return invalid();
        }
        return new RequestContextFacts(FactsStatus.VERIFIED, request.targetIUConcept(), request.requestedFunction(),
                requested, KybernetesOperationCatalogue.hostLocation(), false, signal ? registeredContextId : null);
    }

    private static RequestContextFacts invalid() {
        return new RequestContextFacts(FactsStatus.INVALID, null, null, null, null);
    }
}
