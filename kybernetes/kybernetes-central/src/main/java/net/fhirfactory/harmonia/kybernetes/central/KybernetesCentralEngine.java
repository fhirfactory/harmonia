/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central;

import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiPredicate;
import java.util.function.Function;
import javax.net.ssl.SSLContext;
import com.sun.net.httpserver.HttpsConfigurator;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceEvidenceType;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogue;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer;
import net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseIndependentHaltCoordinator;
import net.fhirfactory.harmonia.kybernetes.central.halt.DatabaseMemberEvidence;
import net.fhirfactory.harmonia.kybernetes.central.halt.HaltPropagationState;
import net.fhirfactory.harmonia.kybernetes.central.halt.MappedPostgresMemberIdentityResolver;
import net.fhirfactory.harmonia.kybernetes.central.halt.PairLossQualifier;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresMemberProbe;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresProbeBatch;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresProbeEvidenceRegistry;
import net.fhirfactory.harmonia.kybernetes.central.halt.PostgresTimelineFence;
import net.fhirfactory.harmonia.kybernetes.central.control.ControlRecoveryVerifier;
import net.fhirfactory.harmonia.kybernetes.central.control.ControlStateRecoveryMonitor;
import net.fhirfactory.harmonia.kybernetes.central.control.KybernetesThemisControlSink;
import net.fhirfactory.harmonia.kybernetes.central.control.PermissionAuthority;
import net.fhirfactory.harmonia.kybernetes.central.http.ComponentEvidenceQualifier;
import net.fhirfactory.harmonia.kybernetes.central.http.KybernetesControlOamRoutes;
import net.fhirfactory.harmonia.kybernetes.central.http.KybernetesHttpApiServer;
import net.fhirfactory.harmonia.kybernetes.central.mesh.JGroupsCentralMesh;
import net.fhirfactory.harmonia.kybernetes.central.repository.AuthoritativePostgres;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcControlStateStore;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcCurrentStateStore;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcRegistrationLeaseReader;
import net.fhirfactory.harmonia.kybernetes.central.repository.JdbcTargetRevisionStore;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceEvidenceSource;
import net.fhirfactory.harmonia.kybernetes.central.service.EssentialServiceAssessor;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneSnapshotReader;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCache;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.SynkrisisReconciler;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;

/**
 * Runnable active/active CentralEngine assembly. PostgreSQL remains the authority; JGroups messages only invalidate
 * local caches and cause a fresh database read. The engine owns operational status, supervision, restrictions and
 * recovery coordination; Themis remains the policy authority, Kleio the audit record owner, and Echo the Logging
 * owner. This class is an assembly API, not an installed launcher or deployment entry point.
 */
public final class KybernetesCentralEngine implements AutoCloseable {
    private static final System.Logger LOGGER = System.getLogger(KybernetesCentralEngine.class.getName());
    private final CentralEngineSettings settings;
    private final Clock clock;
    private final AuthoritativePostgres postgres;
    private final JdbcTargetRevisionStore targets;
    private final JdbcCurrentStateStore registry;
    private final ControlPlaneSnapshotReader snapshotReader;
    private final StateCache stateCache;
    private final PermissionAuthority permissionAuthority;
    private final JdbcControlStateStore controlStates;
    private final ControlStateRecoveryMonitor recoveryMonitor;
    private final ControlRecoveryVerifier recoveryVerifier;
    private final EssentialServiceEvidenceSource serviceEvidenceSource;
    private final KybernetesThemisControlSink themisControlSink;
    private final JGroupsCentralMesh mesh;
    private final PostgresProbeEvidenceRegistry postgresProbeEvidence;
    private final PostgresTimelineFence postgresTimelineFence;
    private final List<PostgresMemberProbe> postgresMemberProbes;
    private final DatabaseIndependentHaltCoordinator haltCoordinator;
    private final DatabaseIndependentHaltRecovery haltRecovery;
    private final KybernetesHttpApiServer httpApi;
    private final ScheduledThreadPoolExecutor reconciliationExecutor;
    private final ScheduledThreadPoolExecutor probeExecutor;
    private final ExecutorService notificationExecutor;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean startAttempted = new AtomicBoolean();
    private final AtomicBoolean reachedOperational = new AtomicBoolean();
    private final AtomicReference<Instant> startupDeadline = new AtomicReference<>();
    private final AtomicReference<StateVersion> publishedVersion = new AtomicReference<>();
    private final AtomicReference<Instant> lastHeartbeatNotice = new AtomicReference<>();
    private final AtomicReference<HaltPropagationState> haltPropagation = new AtomicReference<>();
    private final AtomicBoolean schemaInitialized = new AtomicBoolean();
    private volatile long lastControlEpoch = 1;
    private volatile long lastStateEpoch;
    private volatile StateCacheSnapshot latest;
    /**
     * Wires the accepted stores and host services, then binds recovery verification to this engine's fenced control store.
     *
     * @param settings two-member CentralEngine deployment settings
     * @param dataSource HA-selected PostgreSQL writer DataSource
     * @param tlsContext HTTPS server TLS context, supplied by deployment certificate management
     * @param jgroupsTransport existing authenticated and encrypted JGroups stack configuration
     * @param contextRegistry host AuthorisationContextRegistry shared with the Themis local enforcer
     * @param localAuthoriser actual Themis local policy evaluation service
     * @param passportCodec canonical Themis Passport decoder
     * @param jsonCodec canonical JSON codec
     * @param agentIdentityBinding trusted Passport-to-instance mapping
     * @param evidenceQualifier host-controlled component evidence qualifier
     * @param postgresMemberDataSources one direct DataSource per configured HA member, used for independent probes
     * @param postgresMemberAddresses exact server-address to HA member mapping
     * @param serviceEvidenceSource current Echo and Kybernetes essential-service evidence source
     * @param recoveryVerifierFactory creates a verifier from this engine's fenced control store
     * @param clock trusted CentralEngine clock
     * @throws Exception if Themis composition, storage, listener dependencies or recovery wiring cannot be constructed
     */
    public KybernetesCentralEngine(CentralEngineSettings settings, DataSource dataSource,
                                   SSLContext tlsContext, JGroupsTransportConfiguration jgroupsTransport,
                                   AuthorisationContextRegistry contextRegistry, LocalAuthoriser localAuthoriser,
                                   PassportCodec passportCodec, CanonicalJsonCodec jsonCodec,
                                   BiPredicate<SignedPassport, SoftwareComponentInstanceReference> agentIdentityBinding,
                                   ComponentEvidenceQualifier evidenceQualifier,
                                   Map<String, DataSource> postgresMemberDataSources,
                                   Map<String, String> postgresMemberAddresses,
                                   EssentialServiceEvidenceSource serviceEvidenceSource,
                                   Function<JdbcControlStateStore, ControlRecoveryVerifier> recoveryVerifierFactory,
                                   Clock clock) throws Exception {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.serviceEvidenceSource = Objects.requireNonNull(serviceEvidenceSource, "serviceEvidenceSource");
        Objects.requireNonNull(recoveryVerifierFactory, "recoveryVerifierFactory");
        Objects.requireNonNull(tlsContext, "tlsContext");
        Map<String, DataSource> configuredMemberSources = Map.copyOf(
                Objects.requireNonNull(postgresMemberDataSources, "postgresMemberDataSources"));
        if (!configuredMemberSources.keySet().equals(settings.postgresMemberIds())) {
            throw new IllegalArgumentException("direct PostgreSQL probe sources must match the configured pair");
        }
        postgresProbeEvidence = new PostgresProbeEvidenceRegistry(settings.solutionName(),
                settings.postgresMemberIds(), settings.centralEngineIds(), settings.postgresProbeLifetime(), clock);
        postgresTimelineFence = new PostgresTimelineFence(settings.solutionName(), settings.postgresMemberIds(),
                settings.centralEngineIds(), settings.postgresProbeLifetime(), clock);
        postgresMemberProbes = settings.postgresMemberIds().stream().sorted()
                .map(memberId -> new PostgresMemberProbe(settings.solutionName(), memberId, settings.nodeId(),
                        configuredMemberSources.get(memberId), settings.postgresProbeLifetime(), clock))
                .toList();
        postgres = new AuthoritativePostgres(dataSource, postgresTimelineFence,
                new MappedPostgresMemberIdentityResolver(postgresMemberAddresses));
        TargetXmlCodec targetCodec = new TargetXmlCodec();
        targets = new JdbcTargetRevisionStore(postgres, targetCodec, clock, settings.authorityLease());
        registry = new JdbcCurrentStateStore(postgres, clock, settings.heartbeatLease(),
                settings.maximumObservationLifetime(), settings.maximumClockSkew(), settings.authorityLease());
        JdbcRegistrationLeaseReader registrationLeaseReader = new JdbcRegistrationLeaseReader(postgres, clock);
        snapshotReader = new ControlPlaneSnapshotReader(postgres, targetCodec, clock,
                settings.authorityLease(), settings.maximumObservationLifetime());
        stateCache = new StateCache(new SynkrisisReconciler(settings.solutionName()), clock, this.serviceEvidenceSource);
        permissionAuthority = new PermissionAuthority(clock, settings.grantLifetime());
        controlStates = new JdbcControlStateStore(postgres, clock);
        this.recoveryVerifier = Objects.requireNonNull(recoveryVerifierFactory.apply(controlStates),
                "recoveryVerifier");
        recoveryMonitor = new ControlStateRecoveryMonitor(controlStates, this.recoveryVerifier, clock);
        KybernetesOperationCatalogue operations = new KybernetesOperationCatalogue(contextRegistry);
        KybernetesThemisAuthorizer authorizer = new KybernetesThemisAuthorizer(
                localAuthoriser, operations, clock);
        KybernetesControlOamRoutes controlRoutes = new KybernetesControlOamRoutes(
                controlStates, recoveryMonitor, snapshotReader, authorizer, passportCodec, jsonCodec);
        notificationExecutor = Executors.newSingleThreadExecutor(task -> daemon(task, "kybernetes-notifications"));
        mesh = new JGroupsCentralMesh(settings.nodeId(), settings.clusterName(),
                settings.centralEngineIdsByAddress(), jgroupsTransport, jsonCodec, notificationExecutor,
                this::onPeerNotice);
        mesh.setProbeBatchHandler(this::onPeerProbeBatch);
        haltCoordinator = new DatabaseIndependentHaltCoordinator(settings.nodeId(), settings.solutionName(),
                settings.postgresMemberIds(), settings.postgresProbeLifetime(), new PairLossQualifier(),
                mesh::publish, clock);
        haltRecovery = new DatabaseIndependentHaltRecovery(settings, controlStates, snapshotReader, haltCoordinator,
                postgresProbeEvidence, this.serviceEvidenceSource, this.recoveryVerifier, clock,
                this::projectFreshSource);
        httpApi = new KybernetesHttpApiServer(settings.httpsAddress(), new HttpsConfigurator(tlsContext),
                settings.nodeId(), targets, registry, registrationLeaseReader, serviceEvidenceSource,
                snapshotReader, stateCache, permissionAuthority, authorizer,
                passportCodec, jsonCodec, agentIdentityBinding, evidenceQualifier, recoveryVerifier,
                haltCoordinator::isHalted, this::isStartup, controlRoutes, clock);
        reconciliationExecutor = new ScheduledThreadPoolExecutor(1,
                task -> daemon(task, "kybernetes-reconciliation"));
        reconciliationExecutor.setRemoveOnCancelPolicy(true);
        themisControlSink = new KybernetesThemisControlSink(settings.nodeId(), controlStates,
                () -> latest == null ? 0L : latest.source().currentState().stateEpoch(),
                () -> latest == null ? null : latest.source().authority().targetRevision(),
                mesh::publish, () -> {
                    stateCache.invalidate();
                    latest = null;
                    try {
                        refreshFromAuthority();
                    } catch (Exception unavailable) {
                        // The hold is already durable; an invalid cache fails closed and peers still poll.
                        LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_CENTRAL_THEMIS_REFRESH_UNRESOLVED");
                        stateCache.invalidate();
                    }
                }, clock);
        probeExecutor = new ScheduledThreadPoolExecutor(1,
                task -> daemon(task, "kybernetes-postgres-probes"));
        probeExecutor.setRemoveOnCancelPolicy(true);
    }
    /**
     * Starts the protected mesh and HTTPS listener before attempting PostgreSQL recovery, so pair-loss enforcement
     * remains available during database unavailability. Reconciliation and probe workers begin immediately; failure
     * of the initial schema/read path invalidates the cache but does not stop listeners. Failure to start a listener
     * tears down the attempted assembly and is propagated; a failed/closed start cannot be retried on this instance.
     *
     * @throws Exception if a listener or scheduled lifecycle setup fails
     */
    public synchronized void start() throws Exception {
        if (started.get()) {
            return;
        }
        if (!startAttempted.compareAndSet(false, true)) {
            throw new IllegalStateException("CentralEngine start previously failed or was closed");
        }
        started.set(true);
        try {
            startupDeadline.set(clock.instant().plus(settings.startupGracePeriod()));
            mesh.start();
            httpApi.start();
            long period = Math.max(1, settings.reconciliationInterval().toMillis());
            long probePeriod = Math.max(1, settings.postgresProbeInterval().toMillis());
            reconciliationExecutor.scheduleWithFixedDelay(this::safeRefresh, 0, period, TimeUnit.MILLISECONDS);
            probeExecutor.scheduleWithFixedDelay(this::safeProbe, 0, probePeriod, TimeUnit.MILLISECONDS);
            probePostgresMembers();
            try {
                initializeSchemaAndRefresh();
            } catch (Exception unavailable) {
                LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_CENTRAL_STARTUP_REFRESH_UNRESOLVED");
                stateCache.invalidate();
            }
            publishNotice("STATE_CHANGED", latest);
        } catch (Exception failure) {
            LOGGER.log(System.Logger.Level.ERROR, "KYBERNETES_CENTRAL_START_FAILED");
            started.set(false);
            httpApi.close();
            mesh.close();
            reconciliationExecutor.shutdownNow();
            probeExecutor.shutdownNow();
            notificationExecutor.shutdownNow();
            throw failure;
        }
    }
    /**
     * Returns the current projection only while its authoritative PostgreSQL lease remains current. Expired or
     * invalidated cached content is not returned as fallback authority.
     *
     * @return current reassessed disposable projection, or empty when no valid source lease is available
     */
    public java.util.Optional<StateCacheSnapshot> currentState() {
        return stateCache.current();
    }
    /** Install the Themis reporting contract on the existing protected listener before startup. */
    public void integrity(net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralConfiguration config) {
        if (!settings.equals(config.engineSettings())) throw new IllegalArgumentException("Foreign engine");
        httpApi.integrity(themisControlSink, config, clock, mesh);
    }

    /**
     * Returns the existing Themis control-signal integration bound to this engine's persisted global-hold path.
     *
     * @return Themis-owned signal port implementation; it rejects SYSTEM_HALT
     */
    public ControlSignalSink themisControlSink() {
        return themisControlSink;
    }

    /**
     * Stops listeners and all executor work, then discards local cache material. Durable PostgreSQL state remains
     * unchanged; this method does not imply remote deregistration or deployment shutdown semantics.
     */
    @Override
    public synchronized void close() {
        started.set(false);
        httpApi.close();
        mesh.close();
        reconciliationExecutor.shutdownNow();
        probeExecutor.shutdownNow();
        notificationExecutor.shutdownNow();
        stateCache.invalidate();
    }

    /** Keeps STARTING available only before the grace deadline and before any OPERATIONAL projection was reached. */
    private boolean isStartup() {
        Instant deadline = startupDeadline.get();
        return !reachedOperational.get() && deadline != null && clock.instant().isBefore(deadline);
    }

    /** Refreshes from the authoritative writer and invalidates the local cache on every uncertain outcome. */
    private void safeRefresh() {
        if (!started.get()) {
            return;
        }
        try {
            initializeSchemaAndRefresh();
            haltPropagation.set(haltRecovery.attempt());
            publishIfChanged(latest);
        } catch (Exception unavailable) {
            LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_CENTRAL_REFRESH_UNRESOLVED");
            stateCache.invalidate();
        }
    }

    /** Initializes the target schema once per engine instance, retrying initialization after failure, then reads state. */
    private void initializeSchemaAndRefresh() throws Exception {
        if (schemaInitialized.compareAndSet(false, true)) {
            try {
                targets.initializeSchema();
            } catch (Exception unavailable) {
                schemaInitialized.set(false);
                throw unavailable;
            }
        }
        refreshFromAuthority();
    }

    /** Runs scheduled member probes while live; probe failures never manufacture pair-loss evidence. */
    private void safeProbe() {
        if (started.get()) {
            try {
                probePostgresMembers();
                haltPropagation.set(haltRecovery.attempt());
            } catch (RuntimeException unavailable) {
                LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_CENTRAL_PROBE_OR_RECOVERY_UNRESOLVED");
                haltPropagation.set(haltCoordinator.currentState());
            }
        }
    }

    /** Collects both direct member probes, qualifies local/peer evidence, and broadcasts only the closed probe batch. */
    private void probePostgresMembers() {
        List<DatabaseMemberEvidence> localEvidence = postgresMemberProbes.stream()
                .map(PostgresMemberProbe::probe).toList();
        PostgresProbeBatch batch = new PostgresProbeBatch(settings.nodeId(), settings.solutionName(),
                clock.instant(), localEvidence);
        if (postgresProbeEvidence.accept(settings.nodeId(), batch)) {
            applyProbeEvidence();
        }
        try {
            mesh.publish(batch);
        } catch (Exception unavailable) {
            LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_CENTRAL_PROBE_BATCH_PUBLICATION_UNRESOLVED");
            haltPropagation.set(haltCoordinator.currentState());
        }
    }

    /** Adds mesh-authenticated peer evidence to the transient registry before timeline/pair-loss evaluation. */
    private void onPeerProbeBatch(PostgresProbeBatch batch) {
        if (postgresProbeEvidence.accept(batch.sourceCentralId(), batch)) {
            recordKybernetesMemberHeartbeat(batch.sourceCentralId(), batch.sourceCentralId());
            applyProbeEvidence();
        }
    }

    /** Updates the timeline writer fence and pair-loss halt from current trusted observer evidence. */
    private void applyProbeEvidence() {
        List<DatabaseMemberEvidence> evidence = postgresProbeEvidence.currentEvidence();
        postgresTimelineFence.observe(evidence);
        long controlEpoch = lastControlEpoch;
        long stateEpoch = lastStateEpoch;
        haltPropagation.set(haltCoordinator.evaluatePairLoss(evidence, controlEpoch, stateEpoch));
    }

    /** Reads one coherent writer snapshot, checks recovery, reconciles it, and advances local source epochs. */
    private void refreshFromAuthority() throws Exception {
        var source = snapshotReader.read();
        recoveryMonitor.check(source);
        projectFreshSource(source);
    }

    /** Applies a fresh source tuple to Synkrisis, the service projection and the disposable local cache. */
    private StateCacheSnapshot projectFreshSource(net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot source)
            throws SQLException {
        if (!stateCache.refresh(source, isStartup())) {
            throw new SQLException("STALE_CONTROL_PLANE_SNAPSHOT", "40001");
        }
        StateCacheSnapshot snapshot = stateCache.current().orElseThrow(
                () -> new SQLException("CONTROL_PLANE_SNAPSHOT_EXPIRED", "55000"));
        latest = snapshot;
        lastControlEpoch = snapshot.source().authority().controlEpoch();
        lastStateEpoch = snapshot.source().currentState().stateEpoch();
        haltCoordinator.updateKnownRecipients(snapshot.source().currentState().observations().stream()
                .map(observation -> observation.identity().reference().id() + ":"
                        + observation.identity().incarnation())
                .collect(java.util.stream.Collectors.toSet()));
        if (snapshot.operationalStatus() == net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus.OPERATIONAL
                && snapshot.source().authority().controlState().name().equals("NONE")) {
            reachedOperational.set(true);
        }
        recordKybernetesMemberHeartbeat(settings.nodeId(), settings.nodeId());
        return snapshot;
    }

    /** Records a payload-free member heartbeat only through a configured transient service-evidence ingestion path. */
    private void recordKybernetesMemberHeartbeat(String observerId, String memberId) {
        Instant observedAt = clock.instant();
        try {
            serviceEvidenceSource.recordKybernetesMemberHeartbeat(observerId, memberId, observedAt,
                    minimum(observedAt.plus(settings.heartbeatLease()),
                            observedAt.plus(settings.postgresProbeLifetime())));
        } catch (RuntimeException unavailable) {
            // Missing operational evidence remains indeterminate and cannot be promoted to a positive assessment.
            LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_CENTRAL_MEMBER_EVIDENCE_UNAVAILABLE");
        }
    }


    /** Returns the earliest of all supplied validity limits. */
    private static Instant minimum(Instant... instants) {
        Instant earliest = instants[0];
        for (int index = 1; index < instants.length; index++) {
            if (instants[index].isBefore(earliest)) {
                earliest = instants[index];
            }
        }
        return earliest;
    }

    /** Publishes only invalidation when authority versions change or a bounded Central heartbeat is due. */
    private void publishIfChanged(StateCacheSnapshot snapshot) {
        StateVersion version = StateVersion.of(snapshot);
        StateVersion previous = publishedVersion.get();
        Instant now = clock.instant();
        Instant lastHeartbeat = lastHeartbeatNotice.get();
        boolean changed = !version.equals(previous);
        boolean heartbeatDue = lastHeartbeat == null
                || !now.isBefore(lastHeartbeat.plus(settings.heartbeatLease().dividedBy(3)));
        if (!changed && !heartbeatDue) {
            return;
        }
        publishNotice(changed ? "STATE_CHANGED" : "CENTRAL_HEARTBEAT", snapshot);
    }

    /** Publishes a non-authoritative cache notice; failure is safe because peers independently poll PostgreSQL. */
    private void publishNotice(String reason, StateCacheSnapshot snapshot) {
        if (snapshot == null || !started.get() && !reason.equals("STATE_CHANGED")) {
            return;
        }
        try {
            var authority = snapshot.source().authority();
            mesh.publish(new StateChangeNotice(UUID.randomUUID(), settings.nodeId(), authority.targetRevision(),
                    snapshot.source().currentState().stateEpoch(), authority.controlEpoch(),
                    clock.instant(), reason));
            publishedVersion.set(StateVersion.of(snapshot));
            lastHeartbeatNotice.set(clock.instant());
        } catch (Exception unavailable) {
            // Notices have no authority; receivers still poll and refresh from PostgreSQL.
            LOGGER.log(System.Logger.Level.WARNING, "KYBERNETES_CENTRAL_NOTICE_PUBLICATION_UNRESOLVED");
        }
    }

    /** Ignores unknown/self sources and schedules a fresh authoritative read for a trusted peer notice. */
    private void onPeerNotice(StateChangeNotice notice) {
        if (!settings.centralEngineIds().contains(notice.sourceCentralId())) {
            return;
        }
        if (notice.sourceCentralId().equals(settings.nodeId())) {
            return;
        }
        recordKybernetesMemberHeartbeat(notice.sourceCentralId(), notice.sourceCentralId());
        reconciliationExecutor.execute(this::safeRefresh);
    }

    /** Creates daemon workers whose lifecycle remains subordinate to the engine's explicit close operation. */
    private static Thread daemon(Runnable action, String name) {
        Thread thread = new Thread(action, name);
        thread.setDaemon(true);
        return thread;
    }

    /**
     * Exact authority tuple used to decide whether peers need cache invalidation.
     *
     * @param targetRevision active immutable target revision, if any
     * @param stateEpoch authoritative participant-state epoch
     * @param controlEpoch durable control-decision epoch
     */
    private record StateVersion(Long targetRevision, long stateEpoch, long controlEpoch) {
        /** Extracts only target, state and control versions; computed status is re-derived after peer polling. */
        private static StateVersion of(StateCacheSnapshot snapshot) {
            return new StateVersion(snapshot.source().authority().targetRevision(),
                    snapshot.source().currentState().stateEpoch(), snapshot.source().authority().controlEpoch());
        }
    }
}