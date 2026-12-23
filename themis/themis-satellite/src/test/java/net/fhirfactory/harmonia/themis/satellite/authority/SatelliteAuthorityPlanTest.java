/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite.authority;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralAuthorityHeartbeat;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatSigner;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.heartbeat.SignedCentralHeartbeat;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.satellite.SatelliteAgent;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import net.fhirfactory.harmonia.themis.satellite.authority.LocalPolicyAuthority;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;

/** Executes maintained Themis Satellite test-plan vectors against the local authority boundary. */
class SatelliteAuthorityPlanTest {
    /** A valid heartbeat must not clear a required snapshot verification failure by itself. */
    @Test
    @DisplayName("THEMIS-SATL-0005.01 and THEMIS-RECOV-0001.01 Required snapshot is invalid")
    void requiredSnapshotFailureNeedsACompleteVerifiedReplacement() {
        new SatelliteAuthorityStateTest.TestContext().verifyInvalidRequiredSnapshotCannotBeClearedByHeartbeatAlone();
    }

    /** A local decision consumes the verified snapshot without polling or retrieving Central authority per request. */
    @Test
    @DisplayName("THEMIS-SATL-0006.01 Local PERMIT causes no control-channel request")
    void localDecisionDoesNotRoundTripToCentral() throws Exception {
        SatelliteAuthorityStateTest.TestContext context = new SatelliteAuthorityStateTest.TestContext();
        RecordingChannel channel = new RecordingChannel(context);
        SatelliteAgent agent = new SatelliteAgent("central-node-1", "controlled-identity-evidence", channel,
                context.state, context.heartbeatVerifier, context.snapshotVerifier, context.localAuthoriser(),
                Duration.ofMinutes(5));
        try {
            agent.start();
            int pollsBeforeDecision = channel.pollCount.get();
            assertEquals(DecisionOutcome.PERMIT, agent.authorise(context.passport(), context.request(
                    SatelliteAuthorityStateTest.FUNCTION)).outcome());
            assertEquals(pollsBeforeDecision, channel.pollCount.get());
            assertEquals(0, channel.retrieveCount.get());
        } finally {
            agent.close();
        }
    }

    /** Signed snapshot and heartbeat failure vectors are separately identified and fail closed. */
    @TestFactory
    Stream<DynamicTest> invalidControlMaterialVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-SATL-0005.02 Signed digest mismatches", this::digestMismatchBlocks),
                DynamicTest.dynamicTest("THEMIS-SATL-0005.03 Snapshot signer is untrusted", this::untrustedSnapshotKeyBlocks),
                DynamicTest.dynamicTest("THEMIS-SATL-0005.04 Central node is untrusted", this::untrustedCentralNodeBlocks),
                DynamicTest.dynamicTest("THEMIS-SATL-0005.05 Heartbeat is dated in the future", this::futureHeartbeatBlocks),
                DynamicTest.dynamicTest("THEMIS-SATL-0005.06 Heartbeat is stale", this::staleHeartbeatBlocks),
                DynamicTest.dynamicTest("THEMIS-SATL-0005.07 Currency revision is inconsistent", this::inconsistentCurrencyBlocks),
                DynamicTest.dynamicTest("THEMIS-SATL-0005.08 Heartbeat signature is invalid", this::invalidHeartbeatSignatureBlocks));
    }

    /** The disconnected-operation boundary is exclusive and all invalid outage evidence remains non-permitting. */
    @TestFactory
    Stream<DynamicTest> disconnectedBoundVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-SATL-0006.01 Decision just before the bound", () ->
                        assertStateAt(Duration.ofSeconds(29), AuthorityState.OPERATIONAL)),
                DynamicTest.dynamicTest("THEMIS-SATL-0006.02 Decision at the bound", () ->
                        assertStateAt(Duration.ofSeconds(30), AuthorityState.BLOCKED)),
                DynamicTest.dynamicTest("THEMIS-SATL-0006.03 Decision just after the bound", () ->
                        assertStateAt(Duration.ofSeconds(31), AuthorityState.BLOCKED)),
                DynamicTest.dynamicTest("THEMIS-SATL-0006.04 Stale heartbeat during outage cannot restore authority",
                        this::staleOutageHeartbeatCannotRestore),
                DynamicTest.dynamicTest("THEMIS-SATL-0006.05 Invalid heartbeat during outage cannot restore authority",
                        this::invalidOutageHeartbeatCannotRestore));
    }

    /** Current replacement trust activates new material and rejects retired or obsolete material. */
    @TestFactory
    Stream<DynamicTest> trustRotationVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-SATL-0007.01 Current material is checked under replacement trust",
                        this::replacementTrustActivatesCurrentMaterial),
                DynamicTest.dynamicTest("THEMIS-SATL-0007.02 Old material is rejected after key retirement",
                        this::retiredSnapshotKeyIsRejected),
                DynamicTest.dynamicTest("THEMIS-SATL-0007.03 Obsolete revision signed with a current key is rejected",
                        this::obsoleteCurrentKeySnapshotIsRejected));
    }

    /** A cold start and a restarted instance cannot use cached policy before a new accepted registration. */
    @TestFactory
    Stream<DynamicTest> restartVectors() {
        return Stream.of(
                DynamicTest.dynamicTest("THEMIS-SATL-0008.01 Cold start while Central is unavailable",
                        this::coldStartHasNoAuthority),
                DynamicTest.dynamicTest("THEMIS-SATL-0008.02 Restarted instance has no retained active authority",
                        this::restartDoesNotReusePriorState),
                DynamicTest.dynamicTest("THEMIS-SATL-0008.03 Rejoin after a partition requires re-registration",
                        this::partitionRejoinRegistersAgain));
    }

    /** Atomic activation exposes either a complete old/new authority pair or no active authority. */
    @Test
    @DisplayName("THEMIS-SATL-0004 Atomic snapshot replacement while readers decide")
    void snapshotAndRevisionRemainAnAtomicPairDuringActivation() throws Exception {
        SatelliteAuthorityStateTest.TestContext context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        SatelliteLocalAuthoriser localAuthoriser = context.localAuthoriser();
        assertEquals(DecisionOutcome.PERMIT,
                localAuthoriser.authorise(context.passport(), context.request(SatelliteAuthorityStateTest.FUNCTION)).outcome());
        assertEquals(DecisionOutcome.DENY,
                localAuthoriser.authorise(context.passport(), context.request(Topic.fromCanonicalName("Function=CHANGE")))
                        .outcome());

        PolicyRepositoryContent changedContent = withChangeGrant(context.content);
        RepositoryRevision changedRevision = new RepositoryRevision(2, context.repositoryCodec.sha256(changedContent));
        SignedSnapshot nextSnapshot = context.snapshotSigner.sign(changedContent, changedRevision.number());
        context.clock.set(SatelliteAuthorityStateTest.START.plusSeconds(1));
        SignedCentralHeartbeat nextHeartbeat = context.heartbeatSigner.sign(context.heartbeat(1, Set.of(),
                context.clock.instant(), changedRevision.number(), changedRevision.contentSha256()));
        ExecutorService workers = Executors.newFixedThreadPool(2);
        CountDownLatch refreshRequired = new CountDownLatch(1);
        CountDownLatch allowSnapshot = new CountDownLatch(1);
        CountDownLatch decisionDuringHandover = new CountDownLatch(1);
        try {
            Future<?> activation = workers.submit(() -> {
                assertTrue(context.state.applyHeartbeat(nextHeartbeat, context.heartbeatVerifier));
                refreshRequired.countDown();
                await(allowSnapshot);
                assertTrue(context.state.activateSnapshot(nextSnapshot, context.snapshotVerifier));
            });
            Future<?> readers = workers.submit(() -> {
                await(refreshRequired);
                assertTrue(context.state.activeAuthority().isEmpty());
                assertFalse(localAuthoriser.authorise(context.passport(),
                        context.request(Topic.fromCanonicalName("Function=CHANGE"))).permits());
                decisionDuringHandover.countDown();
            });
            assertTrue(decisionDuringHandover.await(5, TimeUnit.SECONDS));
            allowSnapshot.countDown();
            activation.get(5, TimeUnit.SECONDS);
            readers.get(5, TimeUnit.SECONDS);
        } finally {
            allowSnapshot.countDown();
            workers.shutdownNow();
            assertTrue(workers.awaitTermination(5, TimeUnit.SECONDS));
        }
        LocalPolicyAuthority active = context.state.activeAuthority().orElseThrow();
        assertEquals(2, active.revision().number());
        assertEquals(changedRevision.contentSha256(), active.revision().contentSha256());
        assertEquals(DecisionOutcome.PERMIT,
                localAuthoriser.authorise(context.passport(), context.request(SatelliteAuthorityStateTest.FUNCTION)).outcome());
        assertEquals(DecisionOutcome.PERMIT,
                localAuthoriser.authorise(context.passport(), context.request(Topic.fromCanonicalName("Function=CHANGE")))
                        .outcome());
    }

    private static PolicyRepositoryContent withChangeGrant(PolicyRepositoryContent source) {
        Topic function = Topic.fromCanonicalName("Function=CHANGE");
        TopicMask functionMask = TopicMask.fromCanonicalExpression(function.getCanonicalNameWithVersion(), false);
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), List.of(functionMask),
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()), List.of(functionMask),
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("change-item", "Change",
                List.of(concern), List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        Map<String, AuthorisationProfileItem> items = new java.util.HashMap<>(source.profileItems());
        items.put(item.id(), item);
        Map<String, AuthorisationProfile> profiles = new java.util.HashMap<>(source.profiles());
        AuthorisationProfile reader = profiles.get("reader-profile");
        profiles.put(reader.id(), new AuthorisationProfile(reader.id(), reader.name(),
                List.of("read-item", item.id()), reader.containedProfileIds()));
        return new PolicyRepositoryContent(source.softwareRelease(), source.policies(), items, profiles,
                source.roles());
    }

    private void digestMismatchBlocks() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        SignedSnapshot mismatch = new SignedSnapshot(new RepositoryRevision(1, "b".repeat(64)),
                context.snapshot.keyId(), context.snapshot.canonicalContent(), context.snapshot.signature());
        assertFalse(context.state.activateSnapshot(mismatch, context.snapshotVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void untrustedSnapshotKeyBlocks() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        SignedSnapshot untrusted = new SignedSnapshot(context.snapshot.revision(), "retired-key",
                context.snapshot.canonicalContent(), context.snapshot.signature());
        assertFalse(context.state.activateSnapshot(untrusted, context.snapshotVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void untrustedCentralNodeBlocks() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.state.markRegistered();
        var heartbeat = new CentralAuthorityHeartbeat("untrusted-node", context.snapshot.revision(), 0, 0,
                Set.of(), SatelliteAuthorityStateTest.START);
        assertFalse(context.state.applyHeartbeat(context.heartbeatSigner.sign(heartbeat), context.heartbeatVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void futureHeartbeatBlocks() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.state.markRegistered();
        var future = context.heartbeatSigner.sign(context.heartbeat(0, Set.of(),
                SatelliteAuthorityStateTest.START.plusSeconds(3)));
        assertFalse(context.state.applyHeartbeat(future, context.heartbeatVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void staleHeartbeatBlocks() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.state.markRegistered();
        var stale = context.heartbeatSigner.sign(context.heartbeat(0, Set.of(),
                SatelliteAuthorityStateTest.START.minusSeconds(61)));
        assertFalse(context.state.applyHeartbeat(stale, context.heartbeatVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void inconsistentCurrencyBlocks() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        var newer = context.heartbeatSigner.sign(context.heartbeat(1, Set.of(),
                SatelliteAuthorityStateTest.START.plusSeconds(1), 2, context.snapshot.revision().contentSha256()));
        assertTrue(context.state.applyHeartbeat(newer, context.heartbeatVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
        assertTrue(context.state.activeAuthority().isEmpty());
    }

    private void invalidHeartbeatSignatureBlocks() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        var valid = context.heartbeatSigner.sign(context.heartbeat(1, Set.of(),
                SatelliteAuthorityStateTest.START.plusSeconds(1)));
        byte[] signature = valid.signature();
        signature[0] ^= 0x01;
        var invalid = new SignedCentralHeartbeat(valid.heartbeat(), valid.keyId(), valid.canonicalPayload(), signature);
        assertFalse(context.state.applyHeartbeat(invalid, context.heartbeatVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void assertStateAt(Duration elapsed, AuthorityState expected) {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        context.clock.set(SatelliteAuthorityStateTest.START.plus(elapsed));
        assertEquals(expected, context.state.state());
    }

    private void staleOutageHeartbeatCannotRestore() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        context.clock.set(SatelliteAuthorityStateTest.START.plusSeconds(31));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
        var heartbeat = context.heartbeatSigner.sign(context.heartbeat(0, Set.of(),
                SatelliteAuthorityStateTest.START));
        context.state.applyHeartbeat(heartbeat, context.heartbeatVerifier);
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void invalidOutageHeartbeatCannotRestore() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        context.register();
        assertTrue(context.state.activateSnapshot(context.snapshot, context.snapshotVerifier));
        context.clock.set(SatelliteAuthorityStateTest.START.plusSeconds(31));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
        var valid = context.heartbeatSigner.sign(context.heartbeat(1, Set.of(), context.clock.instant()));
        byte[] signature = valid.signature();
        signature[0] ^= 0x01;
        context.state.applyHeartbeat(new SignedCentralHeartbeat(valid.heartbeat(), valid.keyId(),
                valid.canonicalPayload(), signature), context.heartbeatVerifier);
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void replacementTrustActivatesCurrentMaterial() throws Exception {
        RotatedAuthority rotated = rotatedAuthority(1);
        rotated.state.markRegistered();
        var heartbeat = rotated.heartbeatSigner.sign(new CentralAuthorityHeartbeat("central-node-1",
                rotated.snapshot.revision(), 0, 0, Set.of(), SatelliteAuthorityStateTest.START));
        assertTrue(rotated.state.applyHeartbeat(heartbeat, rotated.heartbeatVerifier));
        assertTrue(rotated.state.activateSnapshot(rotated.snapshot, rotated.snapshotVerifier));
        assertEquals(AuthorityState.OPERATIONAL, rotated.state.state());
    }

    private void retiredSnapshotKeyIsRejected() throws Exception {
        var context = new SatelliteAuthorityStateTest.TestContext();
        KeyPair currentKeys = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        var replacementVerifier = new CryptographicSnapshotVerifier(
                () -> new TrustAnchors(Map.of("replacement-key", currentKeys.getPublic())),
                context.repositoryCodec, context.validator, context.signatures);
        context.state.markRegistered();
        assertFalse(context.state.activateSnapshot(context.snapshot, replacementVerifier));
        assertEquals(AuthorityState.BLOCKED, context.state.state());
    }

    private void obsoleteCurrentKeySnapshotIsRejected() throws Exception {
        RotatedAuthority current = rotatedAuthority(2);
        current.state.markRegistered();
        var heartbeat = current.heartbeatSigner.sign(new CentralAuthorityHeartbeat("central-node-1",
                current.snapshot.revision(), 0, 0, Set.of(), SatelliteAuthorityStateTest.START));
        assertTrue(current.state.applyHeartbeat(heartbeat, current.heartbeatVerifier));
        assertTrue(current.state.activateSnapshot(current.snapshot, current.snapshotVerifier));
        SignedSnapshot obsolete = current.signer.sign(current.content, 1);
        assertFalse(current.state.activateSnapshot(obsolete, current.snapshotVerifier));
        assertEquals(AuthorityState.BLOCKED, current.state.state());
    }

    private RotatedAuthority rotatedAuthority(long revisionNumber) throws Exception {
        var context = new SatelliteAuthorityStateTest.TestContext();
        KeyPair keys = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
        var anchors = new TrustAnchors(Map.of("replacement-key", keys.getPublic()));
        var signatures = new Ed25519SignatureService();
        var heartbeatCodec = new net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec(context.json);
        var signer = new SnapshotSigner(keys.getPrivate(), "replacement-key", context.repositoryCodec,
                context.validator, signatures);
        var snapshotVerifier = new CryptographicSnapshotVerifier(() -> anchors, context.repositoryCodec,
                context.validator, signatures);
        var heartbeatSigner = new CentralHeartbeatSigner(keys.getPrivate(), "replacement-key", heartbeatCodec,
                signatures);
        var heartbeatVerifier = new CentralHeartbeatVerifier(() -> anchors, heartbeatCodec, signatures,
                context.clock, Duration.ofMinutes(1), Duration.ofSeconds(2));
        var snapshot = signer.sign(context.content, revisionNumber);
        var state = new SatelliteAuthorityState(Set.of("central-node-1"), Duration.ofSeconds(30), context.clock);
        return new RotatedAuthority(state, context.content, signer, snapshotVerifier, heartbeatSigner,
                heartbeatVerifier, snapshot);
    }

    private void coldStartHasNoAuthority() {
        var context = new SatelliteAuthorityStateTest.TestContext();
        assertFalse(context.state.registered());
        assertTrue(context.state.activeAuthority().isEmpty());
        assertEquals(AuthorityState.UNREGISTERED, context.state.state());
    }

    private void restartDoesNotReusePriorState() {
        var running = new SatelliteAuthorityStateTest.TestContext();
        running.register();
        assertTrue(running.state.activateSnapshot(running.snapshot, running.snapshotVerifier));
        var restarted = new SatelliteAuthorityStateTest.TestContext();
        assertFalse(restarted.state.registered());
        assertTrue(restarted.state.activeAuthority().isEmpty());
        assertEquals(AuthorityState.UNREGISTERED, restarted.state.state());
    }

    private void partitionRejoinRegistersAgain() throws Exception {
        var context = new SatelliteAuthorityStateTest.TestContext();
        RecordingChannel channel = new RecordingChannel(context);
        SatelliteAgent agent = new SatelliteAgent("central-node-1", "controlled-identity-evidence", channel,
                context.state, context.heartbeatVerifier, context.snapshotVerifier,
                context.localAuthoriser(), Duration.ofMillis(25));
        try {
            agent.start();
            assertEquals(AuthorityState.OPERATIONAL, agent.state());
            agent.transportFailure("SATELLITE_NOT_REGISTERED");
            long deadline = System.nanoTime() + Duration.ofSeconds(3).toNanos();
            while (System.nanoTime() < deadline
                    && (channel.registerCount.get() < 2 || agent.state() != AuthorityState.OPERATIONAL)) {
                Thread.sleep(10);
            }
            assertTrue(channel.registerCount.get() >= 2);
            assertEquals(AuthorityState.OPERATIONAL, agent.state());
        } finally {
            agent.close();
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(5, TimeUnit.SECONDS));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("test activation was interrupted", interrupted);
        }
    }

    private record RotatedAuthority(SatelliteAuthorityState state,
                                    net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent content,
                                    SnapshotSigner signer,
                                    CryptographicSnapshotVerifier snapshotVerifier,
                                    CentralHeartbeatSigner heartbeatSigner,
                                    CentralHeartbeatVerifier heartbeatVerifier,
                                    SignedSnapshot snapshot) {
    }

    private static final class RecordingChannel implements SatelliteControlChannel {
        private final SatelliteAuthorityStateTest.TestContext context;
        private final AtomicInteger registerCount = new AtomicInteger();
        private final AtomicInteger pollCount = new AtomicInteger();
        private final AtomicInteger retrieveCount = new AtomicInteger();
        private SatelliteControlChannel.Listener listener;

        private RecordingChannel(SatelliteAuthorityStateTest.TestContext context) {
            this.context = context;
        }

        @Override
        public void start(Listener listener) {
            this.listener = listener;
        }

        @Override
        public void register(String satelliteNodeId, String identityEvidence) {
            registerCount.incrementAndGet();
            context.register();
            listener.registrationResult(satelliteNodeId, true,
                    context.heartbeatSigner.sign(context.heartbeat(0, Set.of(), context.clock.instant())),
                    context.snapshot);
        }

        @Override
        public void poll(String satelliteNodeId, RepositoryRevision knownRevision) {
            pollCount.incrementAndGet();
        }

        @Override
        public void close() {
        }
    }
}