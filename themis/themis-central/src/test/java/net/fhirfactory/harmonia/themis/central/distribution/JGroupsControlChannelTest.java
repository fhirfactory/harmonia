/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.KeyStore;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlMessage;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.View;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
/** Proves two real JGroups stack instances exchange control bytes under AUTH and SYM_ENCRYPT. */
class JGroupsControlChannelTest {
    @Test
    void authenticatedEncryptedChannelsExchangeCanonicalControlMessages(@TempDir Path directory) throws Exception {
        int firstPort = availablePort();
        int secondPort = availablePort();
        while (secondPort == firstPort) {
            secondPort = availablePort();
        }
        Path keyStorePath = createSharedKeyStore(directory.resolve("jgroups-secret.jceks"));
        List<String> hosts = List.of("127.0.0.1[" + firstPort + "]", "127.0.0.1[" + secondPort + "]");
        String password = "test-jgroups-store-password";
        JGroupsTransportConfiguration firstConfig = new JGroupsTransportConfiguration("127.0.0.1",
                firstPort, hosts, List.of("127.0.0.1/" + firstPort, "127.0.0.1/" + secondPort),
                keyStorePath.toString(), "JCEKS", password, "themis-test");
        JGroupsTransportConfiguration secondConfig = new JGroupsTransportConfiguration("127.0.0.1",
                secondPort, hosts, List.of("127.0.0.1/" + firstPort, "127.0.0.1/" + secondPort),
                keyStorePath.toString(), "JCEKS", password, "themis-test");
        SatelliteControlMessageCodec codec = new SatelliteControlMessageCodec(new CanonicalJsonCodec(),
                new CentralHeartbeatCodec(new CanonicalJsonCodec()));
        CountDownLatch joined = new CountDownLatch(1);
        CountDownLatch messageReceived = new CountDownLatch(1);
        AtomicReference<SatelliteControlMessage> message = new AtomicReference<>();
        JChannel first = null;
        JChannel second = null;
        try {
            first = newChannel(firstConfig, "central-test", codec, joined, messageReceived, message);
            first.connect("themis-control-test");
            second = newChannel(secondConfig, "satellite-test", codec, joined, messageReceived, message);
            second.connect("themis-control-test");
            assertTrue(joined.await(10, TimeUnit.SECONDS), "both members should observe a two-member view");

            SatelliteControlMessage expected = new SatelliteControlMessage.Failure("REPOSITORY_UNAVAILABLE");
            first.send(new BytesMessage(second.getAddress(), codec.encode(expected)));
            assertTrue(messageReceived.await(5, TimeUnit.SECONDS), "Satellite member should receive Central control bytes");
            assertEquals(expected, message.get());
        } finally {
            if (second != null) {
                second.close();
            }
            if (first != null) {
                first.close();
            }
        }
    }

    private JChannel newChannel(JGroupsTransportConfiguration configuration, String nodeName,
                                SatelliteControlMessageCodec codec, CountDownLatch joined,
                                CountDownLatch received, AtomicReference<SatelliteControlMessage> message)
            throws Exception {
        JChannel channel = new JChannel(new ByteArrayInputStream(
                configuration.stackXml().getBytes(StandardCharsets.UTF_8)));
        org.jgroups.protocols.AUTH auth = channel.getProtocolStack().findProtocol(org.jgroups.protocols.AUTH.class);
        assertTrue(auth != null, "AUTH protocol must be installed");
        org.jgroups.auth.FixedMembershipToken token = new org.jgroups.auth.FixedMembershipToken();
        token.setMemberList(String.join(",", configuration.allowedMemberHosts()));
        token.setAuth(auth);
        auth.setAuthToken(token);
        channel.setName(nodeName);
        channel.setReceiver(new Receiver() {
            @Override
            public void receive(Message receivedMessage) {
                try {
                    message.set(codec.decode(java.util.Arrays.copyOfRange(receivedMessage.getArray(),
                            receivedMessage.getOffset(), receivedMessage.getOffset() + receivedMessage.getLength())));
                    received.countDown();
                } catch (RuntimeException invalid) {
                    message.set(null);
                }
            }

            @Override
            public void viewAccepted(View view) {
                if (view.size() == 2) {
                    joined.countDown();
                }
            }
        });
        return channel;
    }

    private Path createSharedKeyStore(Path path) throws Exception {
        char[] password = "test-jgroups-store-password".toCharArray();
        KeyStore store = KeyStore.getInstance("JCEKS");
        store.load(null, password);
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);
        store.setKeyEntry("themis-test", generator.generateKey(), password, null);
        try (var output = Files.newOutputStream(path, java.nio.file.StandardOpenOption.CREATE_NEW,
                java.nio.file.StandardOpenOption.WRITE)) {
            store.store(output, password);
        }
        Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rw-------"));
        return path;
    }

    private static int availablePort() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }
}