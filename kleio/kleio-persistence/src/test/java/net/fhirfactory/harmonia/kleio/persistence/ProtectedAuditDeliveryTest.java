/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditPriority;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditSatellite;
import net.fhirfactory.harmonia.kleio.core.transport.JGroupsAuditExchange;
import net.fhirfactory.harmonia.kleio.core.transport.ProtectedAuditChannel;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import org.jgroups.Address;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * Real loopback protected peers and a disposable PostgreSQL writer. Host facts
 * are synthetic. This test cannot establish deployed Themis or HA authority.
 */
class ProtectedAuditDeliveryTest {
    /** Bind an ephemeral encryption key to both test endpoints without sharing signing keys. */
    private static JGroupsTransportConfiguration config(int port, int peer, Path path, String password) {
        return new JGroupsTransportConfiguration("127.0.0.1", port,
                List.of("127.0.0.1[" + port + "]", "127.0.0.1[" + peer + "]"),
                List.of("127.0.0.1/" + port, "127.0.0.1/" + peer), path.toString(), "JCEKS", password, "audit");
    }

    @Test
    @Timeout(100)
    void protectedReceiptMatchesActualDatabaseAndOriginalReplayRoute(@TempDir Path workspace) throws Exception {
        int first;
        int second;
        try (var a = new ServerSocket(0); var b = new ServerSocket(0)) {
            first = a.getLocalPort();
            second = b.getLocalPort();
        }
        var password = UUID.randomUUID().toString();
        var file = workspace.resolve("group.jceks");
        var keys = KeyStore.getInstance("JCEKS");
        keys.load(null, password.toCharArray());
        keys.setKeyEntry("audit", KeyGenerator.getInstance("AES").generateKey(), password.toCharArray(), null);
        try (var out = Files.newOutputStream(file)) {
            keys.store(out, password.toCharArray());
        }
        var signer = KeyPairGenerator.getInstance("Ed25519");
        var sender = signer.generateKeyPair();
        var receiver = signer.generateKeyPair();
        var central = UUID.randomUUID();
        var satellite = UUID.randomUUID();
        var group = "Audit-" + UUID.randomUUID();
        var operation = new AuditOperation(UUID.randomUUID(), "synthetic-observation", "test-assignment",
                null, null, null, null, null, null);
        byte[] facts = operation.binding();
        try (var provider = new ProtectedAuditChannel(config(first, second, file, password), central,
                     receiver.getPrivate(), new TrustAnchors(Map.of(satellite.toString(), sender.getPublic())), true);
             var client = new ProtectedAuditChannel(config(second, first, file, password), satellite,
                     sender.getPrivate(), new TrustAnchors(Map.of(central.toString(), receiver.getPublic())), false)) {
            start();
            var store = store(dataSource);
            var lateId = UUID.randomUUID();
            var withheld = new java.util.concurrent.CountDownLatch(1);
            var late = new java.util.concurrent.CompletableFuture<JGroupsAuditExchange.VerifiedReceipt>();
            JGroupsAuditExchange.serve(provider, group, new AuditCentral(store, new AuditCentral.Authority() {
                /** Apply the controlled sender checks before the writer sees this occurrence. */
                public AuditCentral.Admission admit(UUID peer, net.fhirfactory.harmonia.model.core.information.entity.AuditParcel source) {
                    if (!peer.equals(satellite)) {
                        throw new SecurityException();
                    }
                    return new AuditCentral.Admission(DETECTOR, operation);
                }

                /** Apply the fixture response gate after the authority has finished processing. */
                public boolean confirm(UUID peer, AuditCentral.Admission admission,
                                       net.fhirfactory.harmonia.model.core.information.entity.AuditParcel persisted) {
                    if (persisted.getIdentifier().equals(lateId)) {
                        try {
                            if (!withheld.await(4, java.util.concurrent.TimeUnit.SECONDS)) {
                                return false;
                            }
                        } catch (InterruptedException stopped) {
                            Thread.currentThread().interrupt();
                            return false;
                        }
                    }
                    return peer.equals(satellite) && admission.operation().equals(operation);
                }
            }));
            var host = new JGroupsAuditExchange.Host() {
                volatile boolean permitted = true;
                /** Signal the late receipt only for the occurrence held past the caller deadline. */
                public void verified(JGroupsAuditExchange.VerifiedReceipt receipt) {
                    if (lateId.equals(receipt.identifier())) {
                        late.complete(receipt);
                    }
                }
                /** Supply this peer’s fixed synthetic operation binding for ordinary capture. */
                public byte[] authorisedBinding(AuditSatellite.Submission input) { return facts.clone(); }
                /** Direct unicast to the independently joined provider in this test. */
                public Address destination() { return provider.address(); }
                /** Correlate the responder and operation before accepting its signed result. */
                public boolean accepts(UUID peer, AuditSatellite.Submission input, byte[] binding) {
                    return permitted && peer.equals(central) && MessageDigest.isEqual(binding, facts);
                }
            };
            var exchange = new JGroupsAuditExchange(client, group, host);
            var limits = new AuditSatellite.Limits(4, 2, Duration.ofMillis(25), Duration.ofSeconds(5),
                    Duration.ofMillis(150));
            try (var dispatch = new AuditSatellite(limits, exchange)) {
                UUID id = UUID.randomUUID();
                var original = parcel(id, PAYLOAD, Map.of(10, DETECTOR));
                var reply = dispatch.submit(original, null, AuditPriority.MANDATORY);
                assertEquals(AuditPersistenceResult.Status.COMMITTED, reply.status());
                assertTrue(reply.persistedParcel().isEmpty());
                assertTrue(reply.confirms(original));
                var established = store.retrieve(id).orElseThrow();
                assertEquals(established.getTimePersisted().orElseThrow(), reply.receipt().orElseThrow().recorded());
                assertStoredValueIsExactAndUnique(id, PAYLOAD);
                var replay = parcel(id, PAYLOAD, Map.of());
                var secondReply = dispatch.submit(replay, null, AuditPriority.HIGH);
                assertTrue(secondReply.confirms(original));
                assertEquals(reply.receipt().orElseThrow().recorded(), secondReply.receipt().orElseThrow().recorded());
                assertEquals(established, store.retrieve(id).orElseThrow());
                var changed = new AuditOperation(UUID.randomUUID(), operation.function(), operation.assignmentReference(),
                        null, null, null, null, null, null);
                assertEquals(AuditPersistenceResult.FailureCode.CONFLICTING_ASSERTION,
                        store.establishBound(original, DETECTOR, changed).failureCode().orElseThrow());
                assertEquals(AuditPersistenceResult.FailureCode.CONFLICTING_ASSERTION,
                        store.establish(original, DETECTOR).failureCode().orElseThrow());
                var delayed = parcel(lateId, PAYLOAD, Map.of());
                var submission = new AuditSatellite.Submission(delayed, null, AuditPriority.MANDATORY, operation);
                var timedOut = exchange.send(List.of(submission), Duration.ofMillis(500));
                assertTrue(timedOut.isEmpty());
                withheld.countDown();
                var proof = late.get(4, java.util.concurrent.TimeUnit.SECONDS);
                assertTrue(proof.matches(delayed));
                assertTrue(proof.matchesOperation(facts, false));
                assertTrue(timedOut.isEmpty());
                assertEquals(1, rowCount("kleio.audit_context", lateId));
                // One consumed budget must prevent that write without suppressing the next signed receipt.
                var expired = parcel(UUID.randomUUID(), PAYLOAD, Map.of());
                var valid = parcel(UUID.randomUUID(), PAYLOAD, Map.of());
                var results = new java.util.concurrent.ConcurrentHashMap<UUID, AuditPersistenceResult>();
                long now = System.nanoTime();
                exchange.deliverUntil(List.of(new AuditSatellite.Submission(expired, null, AuditPriority.MEDIUM),
                                new AuditSatellite.Submission(valid, null, AuditPriority.MEDIUM)),
                        Map.of(expired.getIdentifier(), now - 1, valid.getIdentifier(), now + limits.deadline().toNanos()),
                        result -> results.put(result.identifier(), result));
                assertEquals(1, results.size());
                assertTrue(results.get(valid.getIdentifier()).confirms(valid));
                assertTrue(store.retrieve(expired.getIdentifier()).isEmpty());
                assertStoredValueIsExactAndUnique(valid.getIdentifier(), PAYLOAD);
                host.permitted = false;
                assertEquals(AuditPersistenceResult.Status.UNCONFIRMED,
                        dispatch.submit(replay, null, AuditPriority.MANDATORY).status());
                assertEquals(1, rowCount("kleio.audit_context", id));
            }
        } finally {
            stop();
        }
    }
}
