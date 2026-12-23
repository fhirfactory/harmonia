/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.KeyStore;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.KeyGenerator;
import net.fhirfactory.harmonia.kybernetes.api.domain.StateChangeNotice;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.jgroups.BytesMessage;
import org.jgroups.JChannel;
import org.jgroups.Message;
import org.jgroups.Receiver;
import org.jgroups.View;
import org.jgroups.auth.FixedMembershipToken;
import org.jgroups.protocols.AUTH;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/** Real protected JGroups channel check for Agent state-change invalidation. */
class JGroupsAgentStateListenerTest {
    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    @DisplayName("KYBERNETES-MESH-0001 protected Central notice schedules an Agent state poll")
    void protectedChannelDeliversNonAuthoritativeNotice(@TempDir Path directory) throws Exception {
        int agentPort = availablePort();
        int centralPort = availablePort();
        while (centralPort == agentPort) {
            centralPort = availablePort();
        }
        Path keyStore = createSharedKeyStore(directory.resolve("kybernetes-jgroups.jceks"));
        String password = "kybernetes-test-store-password";
        List<String> discovery = List.of("127.0.0.1[" + agentPort + "]", "127.0.0.1[" + centralPort + "]");
        List<String> members = List.of("127.0.0.1/" + agentPort, "127.0.0.1/" + centralPort);
        JGroupsTransportConfiguration agentConfig = transport(agentPort, discovery, members, keyStore, password);
        JGroupsTransportConfiguration centralConfig = transport(centralPort, discovery, members, keyStore, password);
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        CountDownLatch twoMembers = new CountDownLatch(1);
        CountDownLatch noticeReceived = new CountDownLatch(1);
        AtomicReference<StateChangeNotice> received = new AtomicReference<>();
        ExecutorService pollExecutor = Executors.newSingleThreadExecutor();
        JGroupsAgentStateListener listener = new JGroupsAgentStateListener("kybernetes-agent-test",
                "kybernetes-mesh-test", agentConfig, java.util.Map.of("127.0.0.1/" + centralPort,
                        "central-primary"), json, pollExecutor, notice -> {
                    received.set(notice);
                    noticeReceived.countDown();
                });
        JChannel central = null;
        try {
            listener.start();
            central = new JChannel(new ByteArrayInputStream(centralConfig.stackXml().getBytes(StandardCharsets.UTF_8)));
            configureFixedMembership(central, members);
            central.setName("central-primary");
            central.setReceiver(new Receiver() {
                @Override
                public void viewAccepted(View view) {
                    if (view.size() == 2) {
                        twoMembers.countDown();
                    }
                }

                @Override
                public void receive(Message message) {
                }
            });
            central.connect("kybernetes-mesh-test");
            assertTrue(twoMembers.await(10, TimeUnit.SECONDS), "both protected channel members should join");

            StateChangeNotice expected = new StateChangeNotice(java.util.UUID.randomUUID(), "central-primary",
                    null, 4, 2, Instant.parse("2026-12-13T08:00:00Z"), "STATE_CHANGED");
            central.send(new BytesMessage(null, json.encode(expected.toWireMap())));

            assertTrue(noticeReceived.await(5, TimeUnit.SECONDS), "Agent should schedule a state poll");
            assertEquals(expected, received.get());
        } finally {
            if (central != null) {
                central.close();
            }
            listener.close();
            pollExecutor.shutdownNow();
        }
    }

    private static JGroupsTransportConfiguration transport(int localPort, List<String> discovery,
                                                           List<String> members, Path keyStore, String password) {
        return new JGroupsTransportConfiguration("127.0.0.1", localPort, discovery, members,
                keyStore.toString(), "JCEKS", password, "kybernetes-test");
    }

    private static void configureFixedMembership(JChannel channel, List<String> members) throws Exception {
        AUTH authentication = channel.getProtocolStack().findProtocol(AUTH.class);
        FixedMembershipToken token = new FixedMembershipToken();
        token.setMemberList(String.join(",", members));
        token.setAuth(authentication);
        authentication.setAuthToken(token);
    }

    private static Path createSharedKeyStore(Path path) throws Exception {
        char[] password = "kybernetes-test-store-password".toCharArray();
        KeyStore store = KeyStore.getInstance("JCEKS");
        store.load(null, password);
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);
        store.setKeyEntry("kybernetes-test", generator.generateKey(), password, null);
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