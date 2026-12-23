/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObservation;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalObserver;
import net.fhirfactory.harmonia.echo.api.operational.EchoOperationalPath;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;

/**
 * Bounded, payload-free adapter from established Echo outcomes to the existing Kybernetes Agent observation contract.
 * It never changes Echo delivery policy. Per-path pending reports are coalesced to the newest outcome and delivered
 * asynchronously; Central applies its own source, freshness and quorum qualification before determining service
 * status. Echo owns Logging semantics and persistence; Kybernetes consumes only safe functional outcomes.
 */
public final class KybernetesEchoOperationalObserver implements EchoOperationalObserver, AutoCloseable {
    private final String componentId;
    private final String deploymentScope;
    private final Supplier<ComponentIdentity> identitySupplier;
    private final ObservationReporter reporter;
    private final Map<EchoOperationalPath, EvidenceDescriptor> evidenceByPath;
    private final Duration evidenceLifetime;
    private final Clock clock;
    private final ScheduledThreadPoolExecutor executor;
    private final ConcurrentMap<EchoOperationalPath, ServiceMemberObservation> pending = new ConcurrentHashMap<>();
    private final Set<EchoOperationalPath> scheduled = ConcurrentHashMap.newKeySet();
    private final ConcurrentMap<EchoOperationalPath, AtomicInteger> retryAttempts = new ConcurrentHashMap<>();
    private final AtomicLong accepted = new AtomicLong();
    private final AtomicLong rejected = new AtomicLong();
    private final AtomicLong unresolved = new AtomicLong();
    private final AtomicLong failures = new AtomicLong();
    private final AtomicLong dropped = new AtomicLong();

    /**
     * Binds bounded service mappings, the Agent's current identity and a typed reporting function. One daemon worker
     * serializes callbacks; at most one scheduled retry per configured Echo path can be pending.
     *
     * @param componentId registered Agent component identity
     * @param deploymentScope assessed deployment scope
     * @param identitySupplier current Agent incarnation, resolved at delivery time
     * @param reporter typed service-observation reporting boundary
     * @param evidenceByPath complete configured Echo-path to service-member mapping
     * @param evidenceLifetime validity interval attached to each source observation
     * @param queueCapacity maximum configured paths retained for bounded pending/retry work (1 through 8192)
     * @param clock trusted timestamp source
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if a bound or path/evidence mapping is invalid
     */
    public KybernetesEchoOperationalObserver(String componentId, String deploymentScope,
                                             Supplier<ComponentIdentity> identitySupplier,
                                             ObservationReporter reporter,
                                             Map<EchoOperationalPath, EvidenceDescriptor> evidenceByPath,
                                             Duration evidenceLifetime, int queueCapacity, Clock clock) {
        this.componentId = requireIdentifier(componentId, "componentId");
        this.deploymentScope = requireIdentifier(deploymentScope, "deploymentScope");
        this.identitySupplier = Objects.requireNonNull(identitySupplier, "identitySupplier");
        this.reporter = Objects.requireNonNull(reporter, "reporter");
        this.evidenceByPath = Map.copyOf(Objects.requireNonNull(evidenceByPath, "evidenceByPath"));
        this.evidenceLifetime = Objects.requireNonNull(evidenceLifetime, "evidenceLifetime");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (this.evidenceByPath.isEmpty() || evidenceLifetime.isZero() || evidenceLifetime.isNegative()
                || queueCapacity < this.evidenceByPath.size() || queueCapacity > 8_192) {
            throw new IllegalArgumentException("Echo evidence adapter bounds are invalid");
        }
        this.evidenceByPath.forEach((path, descriptor) -> {
            Objects.requireNonNull(path, "evidence path");
            Objects.requireNonNull(descriptor, "evidence descriptor");
            if (!evidenceTypeFor(path).equals(descriptor.evidenceType())
                    || !serviceIdFor(path).equals(descriptor.serviceId())) {
                throw new IllegalArgumentException("Echo path evidence type is inconsistent");
            }
        });
        executor = new ScheduledThreadPoolExecutor(1, task -> {
            Thread thread = new Thread(task, "kybernetes-echo-evidence");
            thread.setDaemon(true);
            return thread;
        });
        executor.setRemoveOnCancelPolicy(true);
    }

    /**
     * Coalesces outcome-only signals into a bounded asynchronous reporting queue. Unmapped paths are ignored; the
     * observation carries no event data and does not change delivery or persistence outcomes in Echo.
     *
     * @param observation typed Echo outcome
     * @throws NullPointerException if {@code observation} is null
     */
    @Override
    public void observe(EchoOperationalObservation observation) {
        Objects.requireNonNull(observation, "observation");
        EvidenceDescriptor descriptor = evidenceByPath.get(observation.path());
        if (descriptor == null) {
            return;
        }
        Instant observedAt = clock.instant();
        ServiceMemberObservation report = new ServiceMemberObservation(descriptor.serviceId(), deploymentScope,
                descriptor.memberId(), descriptor.evidenceType(), functional(observation), observedAt,
                observedAt.plus(evidenceLifetime));
        retryAttempts.remove(observation.path());
        pending.put(observation.path(), report);
        schedule(observation.path());
    }

    /**
     * Returns bounded observer counters; it never includes event fields or payloads.
     *
     * @return immutable snapshot of accepted, rejected, failed, dropped and pending-path counts
     */
    public ObserverStatistics statistics() {
        return new ObserverStatistics(accepted.get(), rejected.get(), unresolved.get(), failures.get(), dropped.get(),
                pending.size());
    }

    /** Stops reporting and discards any transient unsubmitted outcome. */
    @Override
    public void close() {
        executor.shutdownNow();
        pending.clear();
        scheduled.clear();
        retryAttempts.clear();
    }

    /** Schedules at most one drain per path; executor rejection drops the pending sample instead of blocking Echo. */
    private void schedule(EchoOperationalPath path) {
        schedule(path, 0);
    }

    private void schedule(EchoOperationalPath path, long delayMillis) {
        if (!scheduled.add(path)) {
            return;
        }
        try {
            executor.schedule(() -> drain(path), delayMillis, TimeUnit.MILLISECONDS);
        } catch (RuntimeException saturated) {
            scheduled.remove(path);
            dropped.incrementAndGet();
        }
    }

    /** Sends current non-expired coalesced outcomes and reschedules if a concurrent callback replaced the sample. */
    private void drain(EchoOperationalPath path) {
        boolean retry = false;
        try {
            while (true) {
                ServiceMemberObservation observation = pending.get(path);
                if (observation == null) {
                    break;
                }
                Instant now = clock.instant();
                if (!observation.validUntil().isAfter(now)) {
                    pending.remove(path, observation);
                    retryAttempts.remove(path);
                    dropped.incrementAndGet();
                    continue;
                }
                ComponentIdentity identity = identitySupplier.get();
                if (identity == null) {
                    failures.incrementAndGet();
                    retry = true;
                    break;
                }
                try {
                    ReportResult result = reporter.report(identity, componentId, observation);
                    if (result == ReportResult.ACCEPTED) {
                        accepted.incrementAndGet();
                        pending.remove(path, observation);
                        retryAttempts.remove(path);
                    } else if (result == ReportResult.REJECTED) {
                        rejected.incrementAndGet();
                        pending.remove(path, observation);
                        retryAttempts.remove(path);
                    } else {
                        unresolved.incrementAndGet();
                        retry = true;
                        break;
                    }
                } catch (Exception unavailable) {
                    failures.incrementAndGet();
                    retry = true;
                    break;
                }
            }
        } finally {
            scheduled.remove(path);
            if (pending.containsKey(path)) {
                schedule(path, retry ? nextRetryDelayMillis(path) : 0);
            }
        }
    }

    /** Exponential, capped retry delay keeps partially delivered process-local evidence bounded and non-spinning. */
    private long nextRetryDelayMillis(EchoOperationalPath path) {
        int attempt = retryAttempts.computeIfAbsent(path, ignored -> new AtomicInteger()).incrementAndGet();
        return Math.min(1_000L, 100L << Math.min(attempt - 1, 3));
    }

    /** Maps Echo delivery outcomes to path-specific functional evidence without interpreting event content. */
    private static boolean functional(EchoOperationalObservation observation) {
        return switch (observation.path()) {
            case SYNCHRONOUS_DELIVERY, VIEWER_ADVISORY -> observation.outcome() == DeliveryOutcome.ACCEPTED;
            case PERSISTENCE -> observation.outcome() == DeliveryOutcome.COMMITTED;
            case ASYNCHRONOUS_ADMISSION -> observation.outcome() == DeliveryOutcome.ACCEPTED;
        };
    }

    /** Returns the existing service-evidence category assigned to one established Echo operational path. */
    public static ServiceEvidenceType evidenceTypeFor(EchoOperationalPath path) {
        Objects.requireNonNull(path, "path");
        return switch (path) {
            case SYNCHRONOUS_DELIVERY -> ServiceEvidenceType.ECHO_SYNC_ACK;
            case ASYNCHRONOUS_ADMISSION -> ServiceEvidenceType.ECHO_ASYNC_ADMISSION;
            case PERSISTENCE -> ServiceEvidenceType.ECHO_PERSISTENCE_COMMIT;
            case VIEWER_ADVISORY -> ServiceEvidenceType.ECHO_VIEWER_ADVISORY;
        };
    }

    /** Returns the established service domain for an Echo path; viewer outcomes remain advisory-only. */
    public static String serviceIdFor(EchoOperationalPath path) {
        Objects.requireNonNull(path, "path");
        return switch (path) {
            case SYNCHRONOUS_DELIVERY -> "echo-sync";
            case ASYNCHRONOUS_ADMISSION -> "echo-async";
            case PERSISTENCE -> "echo-persistence";
            case VIEWER_ADVISORY -> "echo-viewer";
        };
    }

    /** Enforces the bounded safe identifier grammar used in operational evidence. */
    private static String requireIdentifier(String value, String name) {
        Objects.requireNonNull(value, name);
        if (!value.matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")) {
            throw new IllegalArgumentException(name + " is malformed");
        }
        return value;
    }

    /** Maps a typed Echo result to the existing Kybernetes observation client without transporting payloads. */
    @FunctionalInterface
    public interface ObservationReporter {
        /**
         * Reports one scoped service-member observation.
         *
         * @param identity current registered Agent incarnation
         * @param componentId registered component identifier
         * @param observation bounded payload-free service evidence
         * @return confirmed reporting outcome; unresolved outcomes are retried only while the evidence remains current
         * @throws Exception if the reporting boundary is unavailable
         */
        ReportResult report(ComponentIdentity identity, String componentId, ServiceMemberObservation observation)
                throws Exception;
    }

    /** Distinguishes confirmed refusal from an outcome that needs bounded retry. */
    public enum ReportResult {
        ACCEPTED,
        REJECTED,
        UNRESOLVED
    }

    /**
     * Validated mapping from an Echo path to its configured service member.
     *
     * @param serviceId bounded service domain
     * @param memberId configured member identity
     * @param evidenceType matching safe outcome category for the Echo path
     */
    public record EvidenceDescriptor(String serviceId, String memberId, ServiceEvidenceType evidenceType) {
        /**
         * Validates the bounded service and member identities.
         *
         * @throws NullPointerException if a required value is null
         * @throws IllegalArgumentException if a service/member identifier is malformed
         */
        public EvidenceDescriptor {
            requireIdentifier(serviceId, "serviceId");
            requireIdentifier(memberId, "memberId");
            Objects.requireNonNull(evidenceType, "evidenceType");
        }
    }

    /**
     * Bounded counters for asynchronous service evidence reporting.
     *
     * @param accepted observations accepted by the reporting boundary
     * @param rejected observations explicitly refused by the reporting boundary
     * @param unresolved observations whose result requires retry while the source evidence remains valid
     * @param failures observations whose local identity/report operation failed
     * @param dropped observations expired or rejected by the bounded executor
     * @param pendingPaths number of paths with a coalesced pending observation
     */
    public record ObserverStatistics(long accepted, long rejected, long unresolved, long failures, long dropped,
                                     int pendingPaths) {
    }
}