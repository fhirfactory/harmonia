/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.agent.control;

import java.time.Duration;
import java.time.Instant;

/**
 * Host-local record of a SYSTEM_HALT and of its most recent authenticated confirmation.
 *
 * <p><b>Responsibility.</b> The latch remembers a database-independent halt directive, identified by a monotonic halt
 * epoch and the control/state epochs it was issued from, so that only a matching, newer, verified clear can release
 * it. It also records when the halt was last confirmed by an authenticated CentralEngine (a re-published directive or
 * a verified poll reporting a durable halt). That instant bounds essential continuation during the halt
 * (HCRL software-0.0.2 DR-8.2).</p>
 *
 * <p><b>Concurrency.</b> Not thread-safe by itself; every call is made while holding the owning
 * {@link HostProcessingGate} monitor.</p>
 */
final class SystemHaltLatch {
    private boolean latched;
    private long haltEpoch;
    private long sourceControlEpoch;
    private long sourceStateEpoch;
    private Instant confirmedAt;

    /**
     * Reports whether an uncleared database-independent halt directive is latched.
     *
     * @return true while the halt has not been cleared by a matching newer authority tuple
     */
    boolean isLatched() {
        return latched;
    }

    /**
     * Latches a strictly newer protected halt directive.
     *
     * @param newHaltEpoch positive epoch greater than the currently latched epoch
     * @param controlEpoch positive control epoch carried by the directive
     * @param stateEpoch non-negative state epoch carried by the directive
     * @param now trusted local receipt time used to bound essential continuation
     * @return true when the directive was newer and is now latched
     */
    boolean latch(long newHaltEpoch, long controlEpoch, long stateEpoch, Instant now) {
        if (newHaltEpoch < 1 || newHaltEpoch <= haltEpoch || controlEpoch < 1 || stateEpoch < 0) {
            return false;
        }
        latched = true;
        haltEpoch = newHaltEpoch;
        sourceControlEpoch = controlEpoch;
        sourceStateEpoch = stateEpoch;
        confirmedAt = now;
        return true;
    }

    /**
     * Latches a halt carried by a trusted control signal whose epoch is also its halt epoch.
     *
     * @param controlEpoch authenticated signal epoch
     * @param stateEpoch state epoch associated with the signal
     * @param now trusted local receipt time
     */
    void latchFromControlSignal(long controlEpoch, long stateEpoch, Instant now) {
        latched = true;
        haltEpoch = Math.max(haltEpoch, controlEpoch);
        sourceControlEpoch = controlEpoch;
        sourceStateEpoch = stateEpoch;
        confirmedAt = now;
    }

    /**
     * Records a re-published confirmation of the currently latched halt.
     *
     * @param confirmedHaltEpoch halt epoch carried by the confirmation
     * @param now trusted local receipt time
     * @return true when the confirmation matched the latched halt epoch
     */
    boolean confirm(long confirmedHaltEpoch, Instant now) {
        if (!latched || confirmedHaltEpoch != haltEpoch) {
            return false;
        }
        confirmedAt = now;
        return true;
    }

    /**
     * Records that a verified authoritative poll reported a durable SYSTEM_HALT.
     *
     * @param now trusted time at which the poll was accepted
     */
    void confirmDurable(Instant now) {
        confirmedAt = now;
    }

    /**
     * Releases the latch only for the exact halt epoch and only when the clear is newer than the halt's source.
     *
     * @param clearedHaltEpoch halt epoch named by the clear
     * @param clearedControlEpoch authoritative control epoch of the clear
     * @param clearedStateEpoch authoritative state epoch of the clear
     * @return true when released
     */
    boolean clear(long clearedHaltEpoch, long clearedControlEpoch, long clearedStateEpoch) {
        if (!latched || clearedHaltEpoch != haltEpoch || clearedControlEpoch <= sourceControlEpoch
                || clearedStateEpoch < sourceStateEpoch) {
            return false;
        }
        latched = false;
        confirmedAt = null;
        return true;
    }

    /**
     * Checks whether a halt confirmation is still inside the half-open continuation window.
     *
     * @param now trusted current time
     * @param bound maximum confirmation age
     * @return true only when the confirmation is not future-dated and is less than {@code bound} old
     */
    boolean confirmedWithin(Instant now, Duration bound) {
        return confirmedAt != null && !now.isBefore(confirmedAt) && now.isBefore(confirmedAt.plus(bound));
    }
}
