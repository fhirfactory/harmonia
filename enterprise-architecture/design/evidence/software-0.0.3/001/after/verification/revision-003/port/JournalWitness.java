/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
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
import net.fhirfactory.harmonia.kleio.core.AuditTiming;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement;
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

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fhirfactory.harmonia.kybernetes.central.launch.ThemisAuditCapture;
import net.fhirfactory.harmonia.kleio.core.AuditCaptureOutcome;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.*;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.themis.central.journal.*;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/** Controlled host with real protected journal, Themis adapter, JGroups and PostgreSQL. */
public class JournalWitness {
    /** Bind an ephemeral encryption key to both test endpoints without sharing signing keys. */
    private static JGroupsTransportConfiguration config(int port, int peer, Path path, String password) {
        return new JGroupsTransportConfiguration("127.0.0.1", port,
                List.of("127.0.0.1[" + port + "]", "127.0.0.1[" + peer + "]"),
                List.of("127.0.0.1/" + port, "127.0.0.1/" + peer), path.toString(), "JCEKS", password, "audit");
    }

    /** No keys or payloads are passed on the command line. */
    public static void main(String[] args) throws Exception {
        Path workspace = Files.createTempDirectory(Path.of(System.getProperty("java.io.tmpdir")), "port-");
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
        var clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);
        var json = new CanonicalJsonCodec();
        byte[] material = new byte[32];
        new java.security.SecureRandom().nextBytes(material);
        var origin = component("source", 2);
        var journal = new SourceJournal(new FileOccurrenceJournal(workspace.resolve("protected/source"), material,
                json), origin, clock);
        UUID id = UUID.randomUUID();
        var event = journal.appendForCapture(new Occurrence(id, Instant.EPOCH, "actor", "context", "observed"));
        var operation = new AuditOperation(UUID.randomUUID(), "synthetic", "assigned", null, 1L,
                "actor", Instant.EPOCH, "observed", null);
        var topic = Topic.builder().addEntry("Component", "Central", "1").build();
        var assignment = new ThemisAuditCapture.Assignment(operation, origin, clock.instant(),
                ContainerMetadata.of(topic, topic, "application/json"),
                ContentMetadata.of(topic, topic, "application/json", ContentDetail.empty()), null,
                List.of(AuditParcel.auditCompartmentTopic()));
        var bytes = json.encode(Map.of("occurrenceId", id.toString(), "originalTime", Instant.EPOCH.toString(),
                "actorIdentity", "actor", "context", "context", "outcomeCode", "observed"));
        var expected = AuditParcel.captured(id, clock.instant(), origin, Map.of(), null,
                SecurityMetadata.of(assignment.compartments()), AuditParcelContent.of(assignment.container(),
                        assignment.metadata(), Content.inline(bytes), AuditParcelContent.checksum(bytes)));
        var ordinary = new AtomicBoolean(true);
        var importing = new AtomicBoolean(false);
        var custody = new ThemisAuditCapture.Host() {
            public SourceJournal authorisedJournal(UUID selection) {
                if (!id.equals(selection) || !importing.get()) {
                    throw new SecurityException();
                }
                return journal;
            }
            public ThemisAuditCapture.Assignment authorise(Occurrence occurrence, boolean fromJournal) {
                if (!(fromJournal ? importing : ordinary).get() || !event.equals(occurrence)) {
                    throw new SecurityException();
                }
                return assignment;
            }
        };
        try (var provider = new ProtectedAuditChannel(config(first, second, file, password), central,
                     receiver.getPrivate(), new TrustAnchors(Map.of(satellite.toString(), sender.getPublic())), true);
             var client = new ProtectedAuditChannel(config(second, first, file, password), satellite,
                     sender.getPrivate(), new TrustAnchors(Map.of(central.toString(), receiver.getPublic())), false)) {
            start();
            var writer = store(dataSource);
            var proof = new AuditEnforcement.Evidence(UUID.randomUUID(), UUID.randomUUID(),
                    AuditEnforcement.Path.JOURNAL_IMPORT);
            var endpoint = new AuditCentral(writer, new AuditCentral.Authority() {
                public AuditCentral.Admission admit(UUID peer, AuditParcel source) {
                    if (!satellite.equals(peer) || !ordinary.get() || !expected.sameAssertion(source)) {
                        throw new SecurityException();
                    }
                    return new AuditCentral.Admission(DETECTOR, operation);
                }
                public AuditCentral.Admission admitJournal(UUID peer, AuditParcel source) {
                    if (!satellite.equals(peer) || !importing.get() || !expected.sameAssertion(source)) {
                        throw new SecurityException();
                    }
                    return new AuditCentral.Admission(DETECTOR, operation, proof);
                }
                public boolean confirm(UUID peer, AuditCentral.Admission admission, AuditParcel stored) {
                    return satellite.equals(peer) && expected.sameAssertion(stored);
                }
            });
            JGroupsAuditExchange.serve(provider, group, new JGroupsAuditExchange.Provider() {
                public AuditPersistenceResult establish(UUID senderId, byte[] binding, AuditParcel source) {
                    long start = System.nanoTime();
                    var result = endpoint.establish(senderId, binding, source);
                    System.out.printf("Outcome %s %s in %d ms%n", result.status(), result.failureCode(),
                            (System.nanoTime() - start) / 1_000_000);
                    return result;
                }
                public AuditPersistenceResult importJournal(UUID senderId, byte[] binding, AuditParcel source) {
                    return endpoint.importJournal(senderId, binding, source);
                }
            });
            var host = new JGroupsAuditExchange.Host() {
                public Address destination() { return provider.address(); }
                public byte[] authorisedBinding(AuditSatellite.Submission input) {
                    if (!ordinary.get() || input.journalImport()) { throw new SecurityException(); }
                    return operation.binding();
                }
                public byte[] authorisedImport(AuditSatellite.Submission input) {
                    if (!importing.get() || !input.journalImport()) { throw new SecurityException(); }
                    return operation.binding();
                }
                public boolean accepts(UUID peer, AuditSatellite.Submission input, byte[] binding) {
                    return central.equals(peer) && MessageDigest.isEqual(binding, operation.binding());
                }
            };
            try (var dispatcher = new AuditSatellite(AuditTiming.supplied().dispatch(),
                    new JGroupsAuditExchange(client, group, host))) {
                var adapter = new ThemisAuditCapture(custody, dispatcher);
                assertEquals(AuditCaptureOutcome.Status.INDETERMINATE, adapter.importOccurrence(id).status());
                assertTrue(adapter.captureConfirmed(event));
                var original = writer.retrieve(id).orElseThrow();
                ordinary.set(false);
                importing.set(true);
                assertFalse(adapter.captureConfirmed(event));
                assertEquals(AuditCaptureOutcome.Status.CONFIRMED, adapter.importOccurrence(id).status());
                assertEquals(original, writer.retrieve(id).orElseThrow());
                assertEquals(1, rowCount("kleio.audit_context", id));
                assertStoredValueIsExactAndUnique(id, bytes);
                assertEquals(List.of(event), journal.replay());
                System.out.println("PASS mandatory adapter, independent purpose checks, journal custody, signed receipt, one exact durable event");
            }
        } finally {
            stop();
        }
    }
}
