/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.transport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.KeyStore;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.api.wire.LogWireCodec;
import net.fhirfactory.harmonia.echo.satellite.transport.DomainChannelConfiguration;
import net.fhirfactory.harmonia.echo.satellite.transport.JGroupsEventSender;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Proves the two real protected JGroups domains deliver typed events and correlated application ACKs in-JVM. */
class JGroupsLogCentralReceiverTest {
    private static final UUID CENTRAL_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
    private static final UUID SATELLITE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");
    private static final String STORE_PASSWORD = "test-jgroups-store-password";

    @Test
    void protectedDomainsCarryEventsAndCorrelatedAcks(@TempDir Path directory) throws Exception {
        Set<Integer> ports = new HashSet<>();
        int centralSyncPort = availablePort(ports);
        int satelliteSyncPort = availablePort(ports);
        int centralAsyncPort = availablePort(ports);
        int satelliteAsyncPort = availablePort(ports);
        Path keyStore = createSharedKeyStore(directory.resolve("echo-jgroups-secret.jceks"));
        KeyPair satelliteKeys = signingKeys();
        KeyPair centralKeys = signingKeys();
        TrustAnchors centralTrust = new TrustAnchors(Map.of(CENTRAL_ID.toString(), centralKeys.getPublic()));
        TrustAnchors satelliteTrust = new TrustAnchors(Map.of(SATELLITE_ID.toString(), satelliteKeys.getPublic()));
        JGroupsTransportConfiguration centralSync = transport(centralSyncPort, satelliteSyncPort, keyStore);
        JGroupsTransportConfiguration satelliteSync = transport(satelliteSyncPort, centralSyncPort, keyStore);
        JGroupsTransportConfiguration centralAsync = transport(centralAsyncPort, satelliteAsyncPort, keyStore);
        JGroupsTransportConfiguration satelliteAsync = transport(satelliteAsyncPort, centralAsyncPort, keyStore);
        BlockingQueue<ReceivedEvent> received = new LinkedBlockingQueue<>();
        BlockingQueue<Acknowledgement> acknowledgements = new LinkedBlockingQueue<>();
        AtomicInteger admissionCalls = new AtomicInteger();
        JGroupsLogCentralReceiver receiver = new JGroupsLogCentralReceiver(CENTRAL_ID,
                Map.of(DeliveryDomain.SYNCHRONOUS,
                                new CentralDomainChannelConfiguration(centralSync, "Log-Event-Synchronous"),
                        DeliveryDomain.ASYNCHRONOUS,
                                new CentralDomainChannelConfiguration(centralAsync, "Log-Event-Asynchronous")),
                new LogWireCodec(), Clock.fixed(NOW, ZoneOffset.UTC), centralKeys.getPrivate(), satelliteTrust,
                (domain, event, source) -> {
                    admissionCalls.incrementAndGet();
                    if (!SATELLITE_ID.equals(source.signerNodeId()) || event.severity().deliveryDomain() != domain) {
                        return false;
                    }
                    received.add(new ReceivedEvent(domain, event));
                    return true;
                });
        JGroupsEventSender sender = new JGroupsEventSender(SATELLITE_ID,
                Map.of(DeliveryDomain.SYNCHRONOUS,
                                new DomainChannelConfiguration(satelliteSync, "Log-Event-Synchronous"),
                        DeliveryDomain.ASYNCHRONOUS,
                                new DomainChannelConfiguration(satelliteAsync, "Log-Event-Asynchronous")),
                new LogWireCodec(), satelliteKeys.getPrivate(), centralTrust);
        try {
            receiver.start();
            sender.start((receivedOn, ack, source) ->
                    acknowledgements.add(new Acknowledgement(receivedOn, ack, source)));
            LogEvent synchronousEvent = event(LogSeverity.ERROR);
            sender.send(DeliveryDomain.SYNCHRONOUS, synchronousEvent);
            assertAcknowledged(synchronousEvent, DeliveryDomain.SYNCHRONOUS, received, acknowledgements);

            LogEvent asynchronousEvent = event(LogSeverity.INFO);
            sender.send(DeliveryDomain.ASYNCHRONOUS, asynchronousEvent);
            assertAcknowledged(asynchronousEvent, DeliveryDomain.ASYNCHRONOUS, received, acknowledgements);

            int outsiderSyncPort = availablePort(ports);
            int outsiderAsyncPort = availablePort(ports);
            UUID outsiderId = UUID.fromString("123e4567-e89b-42d3-a456-426614174003");
            KeyPair outsiderKeys = signingKeys();
            JGroupsEventSender outsider = new JGroupsEventSender(outsiderId,
                    Map.of(DeliveryDomain.SYNCHRONOUS,
                                    new DomainChannelConfiguration(transport(outsiderSyncPort, centralSyncPort, keyStore),
                                            "Log-Event-Synchronous"),
                            DeliveryDomain.ASYNCHRONOUS,
                                    new DomainChannelConfiguration(transport(outsiderAsyncPort, centralAsyncPort, keyStore),
                                            "Log-Event-Asynchronous")), new LogWireCodec(),
                    outsiderKeys.getPrivate(), centralTrust);
            try {
                try {
                    outsider.start((receivedOn, ack, source) ->
                            acknowledgements.add(new Acknowledgement(receivedOn, ack, source)));
                    outsider.send(DeliveryDomain.SYNCHRONOUS, event(LogSeverity.ERROR, outsiderId));
                } catch (RuntimeException rejectedByMembership) {
                    // A membership rejection before send is an acceptable negative result.
                }
                Thread.sleep(500);
                assertEquals(2, admissionCalls.get());
                assertNull(received.poll());
                assertNull(acknowledgements.poll());
            } finally {
                outsider.close();
            }
        } finally {
            sender.close();
            receiver.close();
        }
    }

    private static void assertAcknowledged(LogEvent expected, DeliveryDomain domain,
                                           BlockingQueue<ReceivedEvent> received,
                                           BlockingQueue<Acknowledgement> acknowledgements) throws Exception {
        ReceivedEvent receivedEvent = received.poll(5, TimeUnit.SECONDS);
        Acknowledgement acknowledgement = acknowledgements.poll(5, TimeUnit.SECONDS);
        assertNotNull(receivedEvent, "Central should receive the structured event on its selected channel");
        assertNotNull(acknowledgement, "Satellite should receive a valid application ACK");
        assertEquals(domain, receivedEvent.domain());
        assertEquals(expected, receivedEvent.event());
        assertEquals(domain, acknowledgement.receivedOn());
        assertEquals(expected.eventId(), acknowledgement.acknowledgement().eventId());
        assertEquals(domain, acknowledgement.acknowledgement().domain());
        assertEquals(CENTRAL_ID, acknowledgement.acknowledgement().receiverNodeId());
        assertEquals(CENTRAL_ID, acknowledgement.authenticatedCentralNodeId());
    }

    private static LogEvent event(LogSeverity severity) {
        return event(severity, SATELLITE_ID);
    }

    private static LogEvent event(LogSeverity severity, UUID originatingNodeId) {
        return new LogEventFactory(originatingNodeId, Clock.fixed(NOW, ZoneOffset.UTC)).create(severity,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private static JGroupsTransportConfiguration transport(int localPort, int peerPort, Path keyStore) {
        List<String> hosts = List.of("127.0.0.1[" + localPort + "]", "127.0.0.1[" + peerPort + "]");
        List<String> members = List.of("127.0.0.1/" + localPort, "127.0.0.1/" + peerPort);
        return new JGroupsTransportConfiguration("127.0.0.1", localPort, hosts, members,
                keyStore.toString(), "JCEKS", STORE_PASSWORD, "echo-test");
    }

    private static Path createSharedKeyStore(Path path) throws Exception {
        KeyStore store = KeyStore.getInstance("JCEKS");
        char[] password = STORE_PASSWORD.toCharArray();
        store.load(null, password);
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);
        store.setKeyEntry("echo-test", generator.generateKey(), password, null);
        try (var output = Files.newOutputStream(path)) {
            store.store(output, password);
        }
        Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rw-------"));
        return path;
    }

    private static KeyPair signingKeys() throws Exception {
        return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();
    }

    private static int availablePort(Set<Integer> ports) throws Exception {
        int port;
        do {
            try (ServerSocket socket = new ServerSocket(0)) {
                port = socket.getLocalPort();
            }
        } while (!ports.add(port));
        return port;
    }

    private record ReceivedEvent(DeliveryDomain domain, LogEvent event) {
    }

    private record Acknowledgement(DeliveryDomain receivedOn, ApplicationAcknowledgement acknowledgement,
                                   UUID authenticatedCentralNodeId) {
    }
}