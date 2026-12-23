/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.security;

import java.time.Clock;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;

/** Fail-closed PEP adapter that delegates every business decision to the established Themis local authoriser. */
public final class KybernetesThemisAuthorizer {
    private static final ThreadLocal<net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem>
            REPORT = new ThreadLocal<>();

    /** Only the exact synchronous reporting invocation supplies trusted purpose. */
    public static boolean reporting(net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem item) {
        return item != null && item == REPORT.get();
    }

    private final LocalAuthoriser localAuthoriser;
    private final KybernetesOperationCatalogue operations;
    private final Clock clock;

    /**
     * Binds the host's real Themis decision service, registered contexts and trusted clock. The adapter is a PEP:
     * Kybernetes does not duplicate Themis policy or treat possession of a Passport as a permit.
     *
     * @param localAuthoriser host-local Themis decision service
     * @param operations registered Kybernetes operation contexts
     * @param clock host-trusted request clock
     * @throws NullPointerException if a dependency is null
     */
    public KybernetesThemisAuthorizer(LocalAuthoriser localAuthoriser,
                                      KybernetesOperationCatalogue operations, Clock clock) {
        this.localAuthoriser = Objects.requireNonNull(localAuthoriser, "localAuthoriser");
        this.operations = Objects.requireNonNull(operations, "operations");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Returns true only for a complete aggregate Themis permit; missing inputs, denial, or an authoriser runtime
     * failure produce {@code false}. This method does not persist audit evidence; capture remains owned by the
     * applicable security/audit boundary.
     *
     * @param passport signed identity supplied to Themis for validation
     * @param operation business operation whose fixed context must be permitted
     * @return {@code true} only when Themis returns a non-null permitting decision
     */
    public boolean permits(SignedPassport passport, KybernetesOperation operation) {
        if (passport == null || operation == null) {
            return false;
        }
        try {
            if (REPORT.get() != null) return false;
            var request = operations.request(operation, clock.instant());
            if (operation == KybernetesOperation.THEMIS_INTEGRITY_REPORT) REPORT.set(request.items().get(0));
            try {
                GroupedAuthorisationDecision decision = localAuthoriser.authorise(passport, request);
                return decision != null && decision.permits();
            } finally {
                REPORT.remove();
            }
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}