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

/**
 * Real loopback protected peers and a disposable PostgreSQL writer. Host facts
 * are synthetic. This test cannot establish deployed Themis or HA authority.
 */
class ProcessAuditDeliveryTest {
    /** Exercise fragmentation with one full frame and a short tail in each JVM. */
    private static AuditTiming timing() throws Exception {
        try (var input = ProcessAuditDeliveryTest.class.getResourceAsStream("/kleio-timing.xml")) {
            String xml = new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)
                    .replace("transport.frame\" unit=\"MiB\" value=\"8", "transport.frame\" unit=\"MiB\" value=\"1");
            var result = AuditTiming.read(new java.io.ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            assertEquals(1048576L, result.bytes("transport.frame"));
            return result;
        }
    }

    private static final byte[] LARGE = new byte[1048591];

    /** Bind an ephemeral encryption key to both test endpoints without sharing signing keys. */
    private static JGroupsTransportConfiguration config(int port, int peer, Path path, String password) {
        return new JGroupsTransportConfiguration("127.0.0.1", port,
                List.of("127.0.0.1[" + port + "]", "127.0.0.1[" + peer + "]"),
                List.of("127.0.0.1/" + port, "127.0.0.1/" + peer), path.toString(), "JCEKS", password, "audit");
    }

    @Test
    @Timeout(100)
    void independentSenderRestartsWithoutDuplicatingCommittedEvidence(@TempDir Path workspace) throws Exception {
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
        UUID occurrence = UUID.randomUUID();
        try (var provider = new ProtectedAuditChannel(config(first, second, file, password), central,
                     receiver.getPrivate(), new TrustAnchors(Map.of(satellite.toString(), sender.getPublic())), true, timing())) {
            start();
            var store = store(dataSource);
            JGroupsAuditExchange.serve(provider, group, new AuditCentral(store, new AuditCentral.Authority() {
                /** Apply the controlled sender checks before the writer sees this occurrence. */
                public AuditCentral.Admission admit(UUID peer, net.fhirfactory.harmonia.model.core.information.entity.AuditParcel source) {
                    if (!peer.equals(satellite)) {
                        throw new SecurityException();
                    }
                    return new AuditCentral.Admission(DETECTOR, operation);
                }

                private final UUID importRecord = UUID.randomUUID();
                private final UUID dispatchRecord = UUID.randomUUID();

                /** Attach distinct dispatch and import proof references for this authenticated sender. */
                public AuditCentral.Admission admitJournal(UUID peer,
                        net.fhirfactory.harmonia.model.core.information.entity.AuditParcel source) {
                    if (!peer.equals(satellite) || !source.getIdentifier().equals(occurrence)) {
                        throw new SecurityException();
                    }
                    return new AuditCentral.Admission(DETECTOR, operation, new AuditEnforcement.Evidence(
                            dispatchRecord, importRecord, AuditEnforcement.Path.JOURNAL_IMPORT));
                }

                /** Apply the fixture response gate after the authority has finished processing. */
                public boolean confirm(UUID peer, AuditCentral.Admission admission,
                                       net.fhirfactory.harmonia.model.core.information.entity.AuditParcel persisted) {
                    return peer.equals(satellite) && admission.operation().equals(operation);
                }
            }));
            for (int attempt = 0; attempt < 2; attempt++) {
                // Only the protected group and signing material for this role cross the private pipe.
                Process process = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                        "-Djava.io.tmpdir=" + workspace, "-XX:-UsePerfData", "-cp",
                        System.getProperty("surefire.test.class.path", System.getProperty("java.class.path")),
                        ProcessAuditDeliveryTest.class.getName()).inheritIO()
                        .redirectInput(ProcessBuilder.Redirect.PIPE).start();
                try {
                    try (var out = new java.io.DataOutputStream(process.getOutputStream())) {
                        out.writeBoolean(attempt == 1);
                        out.writeInt(first);
                        out.writeInt(second);
                        out.writeUTF(file.toString());
                        out.writeUTF(password);
                        out.writeUTF(group);
                        out.writeUTF(central.toString());
                        out.writeUTF(satellite.toString());
                        out.writeUTF(occurrence.toString());
                        out.writeUTF(operation.operation().toString());
                        out.writeUTF(java.util.Base64.getEncoder().encodeToString(sender.getPrivate().getEncoded()));
                        out.writeUTF(java.util.Base64.getEncoder().encodeToString(receiver.getPublic().getEncoded()));
                        org.jgroups.util.Util.writeAddress(provider.address(), out);
                    }
                    assertTrue(process.waitFor(25, java.util.concurrent.TimeUnit.SECONDS));
                    assertEquals(0, process.exitValue(), "Sender did not verify durable confirmation");
                    assertStoredValueIsExactAndUnique(occurrence, LARGE);
                    assertEquals(1, rowCount("kleio.audit_context", occurrence));
                    System.out.printf("Synthetic Central PID %d sender PID %d attempt %d confirmed, one durable row%n",
                            ProcessHandle.current().pid(), process.pid(), attempt + 1);
                } finally {
                    if (process.isAlive()) {
                        process.destroyForcibly().waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
                    }
                }
            }
        } finally {
            stop();
        }
    }

    /** Standalone synthetic producer. No database access or in-process provider reference. */
    public static void main(String[] args) throws Exception {
        var in = new java.io.DataInputStream(System.in);
        boolean importing = in.readBoolean();
        int first = in.readInt();
        int second = in.readInt();
        var file = Path.of(in.readUTF());
        var password = in.readUTF();
        var group = in.readUTF();
        var central = UUID.fromString(in.readUTF());
        var satellite = UUID.fromString(in.readUTF());
        var id = UUID.fromString(in.readUTF());
        var operation = new AuditOperation(UUID.fromString(in.readUTF()), "synthetic-observation", "test-assignment",
                null, null, null, null, null, null);
        var factory = java.security.KeyFactory.getInstance("Ed25519");
        var decoder = java.util.Base64.getDecoder();
        var key = factory.generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(decoder.decode(in.readUTF())));
        var peerKey = factory.generatePublic(new java.security.spec.X509EncodedKeySpec(decoder.decode(in.readUTF())));
        Address destination = org.jgroups.util.Util.readAddress(in);
        var host = new JGroupsAuditExchange.Host() {
            /** Supply this peer’s fixed synthetic operation binding for ordinary capture. */
            public byte[] authorisedBinding(AuditSatellite.Submission input) {
                if (importing) { throw new SecurityException(); }
                return operation.binding();
            }
            /** Bind import under the fixture’s distinct journal purpose. */
            public byte[] authorisedImport(AuditSatellite.Submission input) {
                if (!importing) { throw new SecurityException(); }
                return operation.binding();
            }
            /** Direct unicast to the independently joined provider in this test. */
            public Address destination() { return destination; }
            /** Correlate the responder and operation before accepting its signed result. */
            public boolean accepts(UUID peer, AuditSatellite.Submission input, byte[] binding) {
                return peer.equals(central) && MessageDigest.isEqual(binding, operation.binding());
            }
        };
        try (var client = new ProtectedAuditChannel(config(second, first, file, password), satellite, key,
                new TrustAnchors(Map.of(central.toString(), peerKey)), false, timing());
             var dispatch = new AuditSatellite(timing().dispatch(), new JGroupsAuditExchange(client, group, host))) {
            var input = parcel(id, LARGE, Map.of(10, DETECTOR));
            var receipt = importing ? dispatch.importJournal(input, operation)
                    : dispatch.submitMandatory(input, operation);
            assertEquals(AuditPersistenceResult.Status.COMMITTED, receipt.status());
            assertEquals(id, receipt.identifier());
            var proof = receipt.receipt().orElseThrow();
            assertTrue(proof.matchesOperation(operation.binding(), importing));
            assertFalse(proof.matchesOperation(operation.binding(), !importing));
            assertFalse(proof.matchesOperation(new byte[32], importing));
        }
    }
}
