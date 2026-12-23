/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.themis;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;

/**
 * Timed evidence that the host-local Themis Satellite again reports authenticated, current Themis participation
 * after a Kybernetes restriction was applied. This is one input to cause-specific recovery, not proof by itself that
 * every restriction cause or the complete recovery contract has been resolved.
 *
 * <p><b>What this evidence establishes.</b> Themis Central signs and distributes an authority heartbeat only while
 * its own {@code CentralOperationalGate} permits normal operation, and it re-verifies the authoritative repository
 * digest and policy validity while constructing every heartbeat. When repository integrity fails, Themis Central
 * stops heartbeating and requests {@code HOLD_GLOBAL}; it has no separate "resolved" signal. The host-local Satellite
 * reports {@link AuthorityState#OPERATIONAL} only while it holds a verified, trusted heartbeat whose
 * {@code issuedAt + disconnectedOperationBound} is still in the future, together with a verified snapshot matching
 * that heartbeat's revision. Consequently, if the Satellite is OPERATIONAL at an instant at least one
 * {@code disconnectedOperationBound} after the restriction was first observed, the heartbeat that makes it
 * OPERATIONAL was necessarily issued, integrity-checked and signed by a trusted Themis Central <em>after</em> that
 * restriction. That establishes timed, cryptographically attributable Themis participation through existing
 * contracts. It does not establish mandatory AuditEvent capture or replace the separate cause-specific evidence
 * required by DR-8.3.</p>
 *
 * <p><b>Restriction binding.</b> Evidence is bound to one control epoch. The first observation instant of each epoch
 * is recorded locally; a later restriction (higher epoch) restarts the window, so verification of an earlier state can
 * never satisfy a later restriction. The recorded instant is never earlier than the actual restriction, so the window
 * is conservative. After a process restart the window simply restarts, delaying but never accelerating restoration.</p>
 *
 * <p><b>Failure behaviour.</b> A missing, blocked or unregistered Satellite, a state supplier that throws, an
 * epoch lower than the one being tracked, or a clock that moves backwards all yield {@code false}. This class makes
 * no authorisation decision and cannot clear anything by itself; it only contributes one input to the CentralEngine
 * recovery verifier.</p>
 */
public final class ThemisIntegrityRestorationEvidence {
    private final Supplier<AuthorityState> satelliteState;
    private final Duration disconnectedOperationBound;
    private final Clock clock;
    private long trackedEpoch = -1;
    private Instant firstObservedAt;

    /**
     * Binds a current Satellite authority view to its disconnected-operation freshness bound.
     *
     * @param satelliteState current host-local Satellite authority state, for example
     *                       {@link HostLocalThemisSatellite#authorityState()}
     * @param disconnectedOperationBound the same bound configured on the Satellite authority state
     * @param clock trusted host clock shared with the Satellite
     * @throws NullPointerException if an argument is absent
     * @throws IllegalArgumentException if the bound is zero or negative
     */
    public ThemisIntegrityRestorationEvidence(Supplier<AuthorityState> satelliteState,
                                              Duration disconnectedOperationBound, Clock clock) {
        this.satelliteState = Objects.requireNonNull(satelliteState, "satelliteState");
        this.disconnectedOperationBound = Objects.requireNonNull(disconnectedOperationBound,
                "disconnectedOperationBound");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (disconnectedOperationBound.isZero() || disconnectedOperationBound.isNegative()) {
            throw new IllegalArgumentException("disconnectedOperationBound must be positive");
        }
    }

    /**
     * Convenience factory over a composed host-local Satellite and its settings.
     *
     * @param satellite composed host-local Satellite
     * @param settings settings used to compose it
     * @param clock trusted host clock
     * @return restoration evidence bound to that Satellite
     * @throws NullPointerException if an argument is null
     */
    public static ThemisIntegrityRestorationEvidence of(HostLocalThemisSatellite satellite,
                                                        HostSatelliteSettings settings, Clock clock) {
        Objects.requireNonNull(satellite, "satellite");
        Objects.requireNonNull(settings, "settings");
        return new ThemisIntegrityRestorationEvidence(satellite::authorityState,
                settings.disconnectedOperationBound(), clock);
    }

    /**
     * Records the restriction epoch if it is new and reports whether restored Themis integrity is now evidenced.
     * Calls are synchronized because the first-observed instant and epoch together define a conservative restoration
     * window; concurrent verifier runs must not shorten that window.
     *
     * @param restrictionEpoch positive authoritative control epoch of the restriction being considered
     * @return true only when the Satellite is OPERATIONAL at least one disconnected-operation bound after this epoch
     *         was first observed
     * @throws RuntimeException if the trusted clock itself is unavailable; a Satellite-state supplier failure is
     *                          instead treated as absent evidence and returns {@code false}
     */
    public synchronized boolean restoredSince(long restrictionEpoch) {
        if (restrictionEpoch < 1 || restrictionEpoch < trackedEpoch) {
            return false;
        }
        Instant now = clock.instant();
        if (restrictionEpoch != trackedEpoch) {
            trackedEpoch = restrictionEpoch;
            firstObservedAt = now;
            return false;
        }
        if (now.isBefore(firstObservedAt)) {
            // A backwards clock cannot prove ordering; restart the window conservatively.
            firstObservedAt = now;
            return false;
        }
        if (now.isBefore(firstObservedAt.plus(disconnectedOperationBound))) {
            return false;
        }
        try {
            return satelliteState.get() == AuthorityState.OPERATIONAL;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    /**
     * Reports the instant from which restoration can first be evidenced for the tracked epoch, for diagnostics and
     * metrics only.
     *
     * @return earliest possible restoration instant, or {@code null} when no restriction epoch is tracked
     *         (the instant is a time bound, not proof that the Satellite has recovered)
     */
    public synchronized Instant earliestRestorationAt() {
        return firstObservedAt == null ? null : firstObservedAt.plus(disconnectedOperationBound);
    }
}
