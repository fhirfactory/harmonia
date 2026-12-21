/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.net.ServerSocket;
import java.nio.file.Files;
import java.time.Duration;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditPriority;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditReconciliation;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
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
public final class PressureWitness {
    private static final boolean LARGE = "large".equals(System.getenv("KLEIO_MIB"));
    private static final boolean FEASIBILITY = "300".equals(System.getenv("KLEIO_MIB"));

    /** Bind an ephemeral encryption key to both test endpoints without sharing signing keys. */
    private static JGroupsTransportConfiguration config(int port, int peer, Path path, String password) {
        return new JGroupsTransportConfiguration("127.0.0.1", port,
                List.of("127.0.0.1[" + port + "]", "127.0.0.1[" + peer + "]"),
                List.of("127.0.0.1/" + port, "127.0.0.1/" + peer), path.toString(), "JCEKS", password, "audit");
    }

    /** Force pressure at the receiver while an otherwise valid body exceeds only the queue limit on a second target. */
    public static void main(String[] args) throws Exception {
        if ("projection".equals(System.getenv("KLEIO_MIB"))) {
            var mapper = new net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper();
            var data = new byte[300 * 1024 * 1024];
            new java.util.Random(15).nextBytes(data);
            var source = parcel(UUID.randomUUID(),data,Map.of(10,DETECTOR)).established(java.time.Instant.now(),KLEIO_INSTANCE);
            long start = System.nanoTime();
            try {
                mapper.map(source,DETECTOR);
                System.out.println("PASS native projection ms=" + (System.nanoTime()-start)/1000000);
            } catch (RuntimeException error) {
                for (Throwable cause=error; cause!=null; cause=cause.getCause()) {
                    System.out.println("Observed failure " + cause.getClass().getName());
                }
                throw new AssertionError("Projection failed");
            }
            return;
        }
        var workspace = Files.createTempDirectory(Path.of(System.getProperty("java.io.tmpdir")), "ingress-");
        start();
        try {
            var id = UUID.randomUUID();
            var data = new byte[(FEASIBILITY || LARGE ? 300 : 3) * 1024 * 1024];
            new java.util.Random(15).nextBytes(data);
            if (!LARGE) attempt(workspace, id, data, true);
            if (!FEASIBILITY) attempt(workspace, id, data, false);
        } finally {
            stop();
        }
    }

    /** Constrain the profile at both peers and retain identical original occurrence and payload between attempts. */
    private static void attempt(Path workspace, UUID id, byte[] payload, boolean constrained) throws Exception {
        var type = net.fhirfactory.harmonia.kleio.core.AuditTiming.class;
        String xml;
        try (var profile = type.getResourceAsStream("/kleio-timing.xml")) {
            xml = new String(profile.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        var document = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new org.xml.sax.InputSource(new java.io.StringReader(xml)));
        var replacements = Map.of("central.streams","1", "transport.frame","1", "transport.streamWindow","2",
                "central.ingressMemory", constrained ? "68" : "80", "central.queuedContent","1");
        var params = document.getElementsByTagName("parameter");
        for (int i=0; i<params.getLength(); i++) {
            var param = (org.w3c.dom.Element) params.item(i);
            String n = param.getAttribute("name");
            if (!FEASIBILITY && !LARGE && replacements.containsKey(n)) param.setAttribute("value", replacements.get(n));
        }
        var xmlBytes = new java.io.ByteArrayOutputStream();
        javax.xml.transform.TransformerFactory.newInstance().newTransformer().transform(
                new javax.xml.transform.dom.DOMSource(document), new javax.xml.transform.stream.StreamResult(xmlBytes));
        var timing = net.fhirfactory.harmonia.kleio.core.AuditTiming.read(new java.io.ByteArrayInputStream(xmlBytes.toByteArray()));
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
        var operation = new AuditOperation(id, "synthetic-observation", "test-assignment",
                null, null, null, null, null, null);
        byte[] facts = operation.binding();
        try (var provider = new ProtectedAuditChannel(config(first, second, file, password), central,
                     receiver.getPrivate(), new TrustAnchors(Map.of(satellite.toString(), sender.getPublic())), true, timing);
             var client = new ProtectedAuditChannel(config(second, first, file, password), satellite,
                     sender.getPrivate(), new TrustAnchors(Map.of(central.toString(), receiver.getPublic())), false, timing)) {
            var store = store(dataSource);
            long epoch = System.nanoTime();
            JGroupsAuditExchange.serve(provider, group, new AuditCentral(store, new AuditCentral.Authority() {
                /** Apply the controlled sender checks before the writer sees this occurrence. */
                public AuditCentral.Admission admit(UUID peer, net.fhirfactory.harmonia.model.core.information.entity.AuditParcel source) {
                    if (LARGE) System.out.println("Observed admission ms=" + (System.nanoTime()-epoch)/1000000);
                    if (!peer.equals(satellite)) {
                        throw new SecurityException();
                    }
                    return new AuditCentral.Admission(DETECTOR, operation);
                }

                /** Apply the fixture response gate after the authority has finished processing. */
                public boolean confirm(UUID peer, AuditCentral.Admission admission,
                                       net.fhirfactory.harmonia.model.core.information.entity.AuditParcel persisted) {
                    if (LARGE) System.out.println("Observed commit ms=" + (System.nanoTime()-epoch)/1000000);
                    return peer.equals(satellite) && admission.operation().equals(operation);
                }
            }, new CentralCapacity(timing,0,1,()->true)));
            var host = new JGroupsAuditExchange.Host() {
                /** Receiving a valid callback does not bypass the independently checked synchronous result. */
                public void verified(JGroupsAuditExchange.VerifiedReceipt receipt) { }
                /** Supply this peer’s fixed synthetic operation binding for ordinary capture. */
                public byte[] authorisedBinding(AuditSatellite.Submission input) {
                    if (LARGE) System.out.println("Observed send check ms=" + (System.nanoTime()-epoch)/1000000);
                    return facts.clone();
                }
                /** Direct unicast to the independently joined provider in this test. */
                public Address destination() { return provider.address(); }
                /** Correlate the responder and operation before accepting its signed result. */
                public boolean accepts(UUID peer, AuditSatellite.Submission input, byte[] binding) {
                    return peer.equals(central) && MessageDigest.isEqual(binding, facts);
                }
            };
            var exchange = new JGroupsAuditExchange(client, group, host);
            try (var dispatch = new AuditSatellite(timing.dispatch(), exchange)) {
                var control = parcel(UUID.randomUUID(), PAYLOAD, Map.of());
                assertTrue(dispatch.submit(control,null,AuditPriority.HIGH).confirms(control));
                var original = parcel(id, payload, Map.of(10, DETECTOR));
                var custody = Files.createTempDirectory(workspace, "private-");
                var owner = new AuditReconciliation.Host() {
                    /** Only the selected operation is eligible in this test. */
                    public AuditOperation operation(AuditParcel p, InformationUnit unit) { return operation; }
                    /** Accept the single original occurrence. */
                    public boolean permitted(AuditSatellite.Submission input) { return id.equals(input.parcel().getIdentifier()); }
                    /** The synthetic occurrence predates the test. */
                    public void escalate(UUID occurrence, long age) { assertEquals(id, occurrence); }
                    /** A storage error cannot stand in for authenticated pressure. */
                    public void fault() { fail("Unexpected custody error"); }
                };
                AuditPersistenceResult reply;
                try (var recovery = new AuditReconciliation(custody, KeyGenerator.getInstance("AES").generateKey(),
                        timing, java.time.Clock.systemUTC(), dispatch, owner)) {
                    long start = System.nanoTime();
                    reply = recovery.capture(original, operation, false);
                    if (LARGE) {
                        System.out.println("Observed Context=" + rowCount("kleio.audit_context",id) + " Value=" + rowCount("kleio.audit_value",id));
                        System.out.printf("Observed 300 MiB trial ms=%d status=%s reason=%s outstanding=%d%n",
                                (System.nanoTime()-start)/1_000_000, reply.status(), reply.failureCode(), recovery.outstanding());
                    }
                    if (FEASIBILITY) {
                        long elapsed = java.util.concurrent.TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
                        System.out.printf("Observed 300 MiB custody and first attempt elapsedMs=%d status=%s reason=%s outstanding=%d%n",
                                elapsed, reply.status(), reply.failureCode(), recovery.outstanding());
                        assertEquals(1, recovery.outstanding());
                        assertTrue(original.sameAssertion(recovery.outstanding(id).parcel()));
                        assertTrue(reply.receipt().isEmpty());
                        assertEquals(0,rowCount("kleio.audit_context",id));
                        assertEquals(0,rowCount("kleio.audit_value",id));
                        System.out.println("PASS original retained and no false confirmation, large delivery unproved");
                        return;
                    }
                    assertEquals(constrained ? 1 : 0, recovery.outstanding());
                    if (constrained) assertTrue(original.sameAssertion(recovery.outstanding(id).parcel()));
                }
                if (constrained) {
                    assertEquals(AuditPersistenceResult.Status.UNCONFIRMED,reply.status());
                    assertEquals(AuditPersistenceResult.FailureCode.DISPATCH_FULL,reply.failureCode().orElseThrow());
                    assertTrue(reply.receipt().isEmpty());
                    assertEquals(0,rowCount("kleio.audit_context",id));
                    assertEquals(0,rowCount("kleio.audit_value",id));
                    System.out.println("PASS signed ingress refusal through mandatory custody, exact outstanding assertion, no receipt or rows");
                } else {
                    assertTrue(reply.confirms(original));
                    assertStoredValueIsExactAndUnique(id,payload);
                    System.out.println(LARGE ? "PASS 300 MiB protected transfer, receipt, exact unique Value" : "PASS 3 MiB payload above 1 MiB queue, direct admission over multiple frames");
                }
                assertTrue(dispatch.submit(control,null,AuditPriority.HIGH).confirms(control));
            }
        }
    }
}
