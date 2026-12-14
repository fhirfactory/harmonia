/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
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
    private final ThreadPoolExecutor executor;
    private final ConcurrentMap<EchoOperationalPath, ServiceMemberObservation> pending = new ConcurrentHashMap<>();
    private final Set<EchoOperationalPath> scheduled = ConcurrentHashMap.newKeySet();
    private final AtomicLong accepted = new AtomicLong();
    private final AtomicLong rejected = new AtomicLong();
    private final AtomicLong failures = new AtomicLong();
    private final AtomicLong dropped = new AtomicLong();

    /**
     * Binds bounded service mappings, the Agent's current identity and a typed reporting function. One daemon worker
     * serializes callbacks, while the bounded queue and per-path coalescing prevent logging pressure from creating an
     * unbounded Kybernetes work backlog.
     *
     * @param componentId registered Agent component identity
     * @param deploymentScope assessed deployment scope
     * @param identitySupplier current Agent incarnation, resolved at delivery time
     * @param reporter typed service-observation reporting boundary
     * @param evidenceByPath complete configured Echo-path to service-member mapping
     * @param evidenceLifetime validity interval attached to each source observation
     * @param queueCapacity bounded asynchronous queue capacity (1 through 8192)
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
                || queueCapacity < 1 || queueCapacity > 8_192) {
            throw new IllegalArgumentException("Echo evidence adapter bounds are invalid");
        }
        this.evidenceByPath.forEach((path, descriptor) -> {
            Objects.requireNonNull(path, "evidence path");
            Objects.requireNonNull(descriptor, "evidence descriptor");
            if (!expectedEvidenceType(path).equals(descriptor.evidenceType())) {
                throw new IllegalArgumentException("Echo path evidence type is inconsistent");
            }
        });
        executor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(queueCapacity), task -> {
            Thread thread = new Thread(task, "kybernetes-echo-evidence");
            thread.setDaemon(true);
            return thread;
        }, new ThreadPoolExecutor.AbortPolicy());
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
        pending.put(observation.path(), report);
        schedule(observation.path());
    }

    /**
     * Returns bounded observer counters; it never includes event fields or payloads.
     *
     * @return immutable snapshot of accepted, rejected, failed, dropped and pending-path counts
     */
    public ObserverStatistics statistics() {
        return new ObserverStatistics(accepted.get(), rejected.get(), failures.get(), dropped.get(), pending.size());
    }

    /** Stops reporting and discards any transient unsubmitted outcome. */
    @Override
    public void close() {
        executor.shutdownNow();
        pending.clear();
        scheduled.clear();
    }

    /** Schedules at most one drain per path; executor rejection drops the pending sample instead of blocking Echo. */
    private void schedule(EchoOperationalPath path) {
        if (!scheduled.add(path)) {
            return;
        }
        try {
            executor.execute(() -> drain(path));
        } catch (RuntimeException saturated) {
            scheduled.remove(path);
            dropped.incrementAndGet();
        }
    }

    /** Sends current non-expired coalesced outcomes and reschedules if a concurrent callback replaced the sample. */
    private void drain(EchoOperationalPath path) {
        try {
            ServiceMemberObservation observation;
            while ((observation = pending.remove(path)) != null) {
                Instant now = clock.instant();
                if (!observation.validUntil().isAfter(now)) {
                    dropped.incrementAndGet();
                    continue;
                }
                ComponentIdentity identity = identitySupplier.get();
                if (identity == null) {
                    failures.incrementAndGet();
                    continue;
                }
                try {
                    if (reporter.report(identity, componentId, observation)) {
                        accepted.incrementAndGet();
                    } else {
                        rejected.incrementAndGet();
                    }
                } catch (Exception unavailable) {
                    failures.incrementAndGet();
                }
            }
        } finally {
            scheduled.remove(path);
            if (pending.containsKey(path)) {
                schedule(path);
            }
        }
    }

    /** Maps Echo delivery outcomes to path-specific functional evidence without interpreting event content. */
    private static boolean functional(EchoOperationalObservation observation) {
        return switch (observation.path()) {
            case SYNCHRONOUS_DELIVERY, VIEWER_ADVISORY -> observation.outcome() == DeliveryOutcome.ACCEPTED;
            case PERSISTENCE -> observation.outcome() == DeliveryOutcome.COMMITTED;
            case ASYNCHRONOUS_ADMISSION -> observation.outcome() == DeliveryOutcome.PENDING
                    || observation.outcome() == DeliveryOutcome.ACCEPTED;
        };
    }

    /** Keeps configured evidence categories aligned with the upstream Echo path being observed. */
    private static ServiceEvidenceType expectedEvidenceType(EchoOperationalPath path) {
        return switch (path) {
            case SYNCHRONOUS_DELIVERY -> ServiceEvidenceType.ECHO_SYNC_ACK;
            case ASYNCHRONOUS_ADMISSION -> ServiceEvidenceType.ECHO_ASYNC_ADMISSION;
            case PERSISTENCE -> ServiceEvidenceType.ECHO_PERSISTENCE_COMMIT;
            case VIEWER_ADVISORY -> ServiceEvidenceType.ECHO_VIEWER_ADVISORY;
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
         * @return true when the reporting boundary accepted the observation
         * @throws Exception if the reporting boundary is unavailable
         */
        boolean report(ComponentIdentity identity, String componentId, ServiceMemberObservation observation)
                throws Exception;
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
     * @param failures observations whose local identity/report operation failed
     * @param dropped observations expired or rejected by the bounded executor
     * @param pendingPaths number of paths with a coalesced pending observation
     */
    public record ObserverStatistics(long accepted, long rejected, long failures, long dropped,
                                     int pendingPaths) {
    }
}