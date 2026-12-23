/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.time.Clock;
import net.fhirfactory.harmonia.kleio.core.AuditTiming;
import java.time.Duration;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;

/**
 * Standalone Themis reporting port. The host owns the protected observation,
 * original evidence reference and applicable essential authority. The reporting
 * privilege never supplies an operational decision. Failure keeps the exact
 * observation pending and propagates to the local processing gate.
 */
public final class ThemisIntegritySender implements ControlSignalSink {
    /** The deployment verifies the actual local origin, protected evidence, designation and selected destination. */
    public interface Host {
        /** Atomically retain the verified original, or reopen it unchanged for this occurrence. */
        ThemisIntegrityReport retain(UUID occurrence, String reason);
        /** Withhold the credential unless the local evidence and operational scope remain valid. */
        SignedPassport reporter(ThemisIntegrityReport original);
        /** Deliver via one bounded CP-Mesh binding and verify the exact receipt before returning its epoch. */
        long deliver(ThemisIntegrityReport original, SignedPassport credential) throws Exception;
        /** Durably associate the authenticated outcome with the original report before releasing custody. */
        void handled(ThemisIntegrityReport original, long epoch);
        /** Escalate through protected supervision. The original occurrence remains outstanding. */
        void escalate(UUID occurrence);
    }

    private final IntegrityCustody custody;
    private final Host host;
    private final KybernetesThemisAuthorizer authority;
    private final Clock clock;
    private final Duration skew;
    private final Duration lifetime;
    private final ControlSignalSink other;
    private final AuditTiming timing;
    private final java.util.Set<UUID> escalated = new java.util.HashSet<>();
    private UUID previous;

    /** A supervisor can distinguish an outstanding backoff from a new delivery failure. */
    private static final class Deferred extends IllegalStateException { }

    /** Non-repository requests retain their existing local handling and cannot use the reporting grant. */
    public ThemisIntegritySender(IntegrityCustody custody, Host host, KybernetesThemisAuthorizer authority, Clock clock,
                                 Duration skew, Duration lifetime, AuditTiming timing, ControlSignalSink other) {
        this.custody = Objects.requireNonNull(custody);
        this.host = Objects.requireNonNull(host);
        this.authority = Objects.requireNonNull(authority);
        this.clock = Objects.requireNonNull(clock);
        this.skew = Objects.requireNonNull(skew);
        this.lifetime = Objects.requireNonNull(lifetime);
        this.other = Objects.requireNonNull(other);
        this.timing = Objects.requireNonNull(timing);
        if (skew.isNegative() || lifetime.compareTo(skew) <= 0) throw new IllegalArgumentException("Invalid validity");
    }

    /** Reuse the probe occurrence across loss of the original Themis process. */
    @Override public java.util.Optional<UUID> pendingIntegrityProbe() {
        return custody.outstanding().stream()
                .filter(r -> r.reason().equals("THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE"))
                .map(ThemisIntegrityReport::occurrence).findFirst();
    }

    /** Rotate through retained observations so one expired or denied occurrence cannot starve a later one. */
    @Override public synchronized boolean reconcileIntegrity() {
        var pending = custody.outstanding();
        if (pending.isEmpty()) return true;
        int next = 0;
        for (int i = 0; i < pending.size(); i++) {
            if (pending.get(i).occurrence().equals(previous)) next = (i + 1) % pending.size();
        }
        var report = pending.get(next);
        previous = report.occurrence();
        try {
            request(previous, ControlSignal.HOLD_GLOBAL, report.reason());
        } catch (Deferred deferred) {
            return false;
        }
        return custody.outstanding().isEmpty();
    }

    /** A newly detected occurrence gets a new identity. Retry always uses the retained identity overload. */
    @Override public void request(ControlSignal signal, String reason) {
        request(UUID.randomUUID(), signal, reason);
    }

    /** Only the established integrity probe and verified repository integrity failure enter this path. */
    @Override public synchronized void request(UUID occurrence, ControlSignal signal, String reason) {
        if (signal != ControlSignal.HOLD_GLOBAL || !("THEMIS_REPOSITORY_INTEGRITY_FAILURE".equals(reason)
                || "THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE".equals(reason))) {
            other.request(occurrence, signal, reason);
            return;
        }
        var report = custody.original(occurrence).orElseGet(() -> host.retain(occurrence, reason));
        if (!report.occurrence().equals(occurrence) || !report.reason().equals(reason))
            throw new SecurityException("Unverified integrity occurrence");
        if (custody.retain(report) > 0) return;
        var now = clock.instant();
        boolean current = report.current(now, skew, lifetime);
        if ((!current || !now.isBefore(report.observed().plus(timing.duration("agent.escalation"))))
                && !escalated.contains(occurrence)) {
            host.escalate(occurrence);
            escalated.add(occurrence);
        }
        if (!current) throw new SecurityException("Integrity observation expired");
        if (!custody.reserve(report, now.toEpochMilli(), timing))
            throw new Deferred();
        var passport = host.reporter(report);
        if (!authority.permits(passport, KybernetesOperation.THEMIS_INTEGRITY_REPORT)
                || !report.current(clock.instant(), skew, lifetime))
            throw new SecurityException("Integrity reporting withheld");
        try {
            long epoch = host.deliver(report, passport);
            if (epoch < 1) throw new IllegalStateException("Missing durable outcome");
            host.handled(report, epoch);
            custody.handled(report, epoch);
            escalated.remove(occurrence);
        } catch (Exception unresolved) {
            if (unresolved instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IllegalStateException("THEMIS_INTEGRITY_REPORT_UNRESOLVED");
        }
    }
}
