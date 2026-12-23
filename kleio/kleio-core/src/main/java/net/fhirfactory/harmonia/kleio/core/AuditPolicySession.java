/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.time.Clock;
import java.util.Objects;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;

/**
 * A host-owned authenticated producer session. Bind it independently at the
 * sender and at Central. Only the host may resolve the credential for the
 * authenticated member. A mandatory priority never selects the exceptional path.
 */
public final class AuditPolicySession {
    private final AuditInvocationAuthority invocations;
    private final LocalAuthoriser satellite;
    private final Supplier<SignedPassport> credential;
    private final Clock clock;

    /** Resolve the current Passport on every attempt. Do not pin an initial grant across retries. */
    public AuditPolicySession(AuditInvocationAuthority invocations, LocalAuthoriser satellite,
                              Supplier<SignedPassport> credential, Clock clock) {
        this.invocations = Objects.requireNonNull(invocations);
        this.satellite = Objects.requireNonNull(satellite);
        this.credential = Objects.requireNonNull(credential);
        this.clock = Objects.requireNonNull(clock);
    }

    /** Require the specific registered purpose. A local denial or error cannot trigger exceptional fallback. */
    public void require(AuditInvocationAuthority.Purpose purpose) {
        if (!invocations.decide(satellite, credential.get(), purpose).permits()) {
            throw new SecurityException("Audit authority withheld");
        }
    }

    /** Recheck validity after adjudication. The independently qualified exception never covers import. */
    public AuditEnforcement.Path verify(AuditEnforcement.Facts facts, boolean importing) {
        var path = AuditEnforcement.check(facts, importing, clock.instant());
        if (path != AuditEnforcement.Path.EXCEPTIONAL) {
            require(importing ? AuditInvocationAuthority.Purpose.JOURNAL_IMPORT
                    : AuditInvocationAuthority.Purpose.SUBMISSION);
        }
        return AuditEnforcement.check(facts, importing, clock.instant());
    }
}
