/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.themis.central.operation.PostgresMemberProbe.Result;
import net.fhirfactory.harmonia.themis.central.support.DriverManagerDataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Exercises the production pgjdbc connection path against bounded PostgreSQL protocol responders. */
class PostgresMemberProbeTest {
    @Test
    @DisplayName("a refused TCP connection is the only synthetic wire result that establishes member unreachability")
    void refusedEndpointIsUnreachable() throws Exception {
        int port;
        try (ServerSocket reservation = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            port = reservation.getLocalPort();
        }

        assertEquals(Result.UNREACHABLE, probe(port, "disable", 2));
    }

    @Test
    @DisplayName("PostgreSQL authentication and server rejection remain distinct from member loss")
    void serverAuthenticationAndStartupRejectionsAreNotMemberLoss() throws Exception {
        assertEquals(Result.AUTHENTICATION_FAILED,
                probeWithResponder("disable", 2, socket -> sendErrorResponse(socket, "28P01")));
        assertEquals(Result.CONNECTION_REJECTED,
                probeWithResponder("disable", 2, socket -> sendErrorResponse(socket, "57P03")));
    }

    @Test
    @DisplayName("SSL negotiation rejection and TLS handshake failure do not establish member loss")
    void sslRejectionAndTlsFailureAreClassifiedSeparately() throws Exception {
        assertEquals(Result.CONNECTION_REJECTED,
                probeWithResponder("require", 2, PostgresMemberProbeTest::rejectSslRequest));
        assertEquals(Result.TLS_FAILED,
                probeWithResponder("require", 2, PostgresMemberProbeTest::failTlsHandshake));
    }

    @Test
    @DisplayName("an accepted socket that closes or stalls remains an indeterminate member observation")
    void closedAndSilentAcceptedSocketsRemainIndeterminate() throws Exception {
        assertEquals(Result.INDETERMINATE,
                probeWithResponder("disable", 2, socket -> { }));
        assertEquals(Result.INDETERMINATE,
                probeWithResponder("disable", 1, socket -> Thread.sleep(2500)));
    }

    private static Result probeWithResponder(String sslMode, int socketTimeout, SocketResponder responder)
            throws Exception {
        try (ServerSocket server = new ServerSocket()) {
            server.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
            return runProbe(server, sslMode, socketTimeout, responder);
        }
    }

    private static Result runProbe(ServerSocket server, String sslMode, int socketTimeout,
                                   SocketResponder responder) throws Exception {
        CountDownLatch finished = new CountDownLatch(1);
        AtomicReference<Throwable> serverFailure = new AtomicReference<>();
        Thread serverThread = new Thread(() -> {
            try (Socket socket = server.accept()) {
                responder.respond(socket);
            } catch (Exception failure) {
                serverFailure.set(failure);
            } finally {
                finished.countDown();
            }
        }, "postgres-member-probe-test-server");
        serverThread.setDaemon(true);
        serverThread.start();

        Result result;
        try {
            result = probe(server.getLocalPort(), sslMode, socketTimeout);
        } finally {
            server.close();
        }
        if (!finished.await(3, TimeUnit.SECONDS)) {
            throw new AssertionError("PostgreSQL protocol responder did not finish within the bounded interval");
        }
        if (serverFailure.get() != null) {
            throw new AssertionError("PostgreSQL protocol responder failed", serverFailure.get());
        }
        return result;
    }

    private static Result probe(int port, String sslMode, int socketTimeout) {
        String url = "jdbc:postgresql://127.0.0.1:" + port + "/themis?connectTimeout=2&socketTimeout="
                + socketTimeout + "&sslmode=" + sslMode;
        return new PostgresMemberProbe(new DriverManagerDataSource(url, "probe", "test-password")).probe();
    }

    private static void sendErrorResponse(Socket socket, String sqlState) throws IOException {
        DataInputStream input = new DataInputStream(socket.getInputStream());
        int length = input.readInt();
        int protocol = input.readInt();
        if (protocol == 80877103) {
            throw new IOException("unexpected SSL request in a non-SSL test");
        }
        input.readNBytes(length - Integer.BYTES * 2);

        byte[] fields = new byte[]{
                'S', 'F', 'A', 'T', 'A', 'L', 0,
                'C', (byte) sqlState.charAt(0), (byte) sqlState.charAt(1), (byte) sqlState.charAt(2),
                (byte) sqlState.charAt(3), (byte) sqlState.charAt(4), 0,
                'M', 'c', 'o', 'n', 't', 'r', 'o', 'l', 'l', 'e', 'd', ' ', 'r', 'e', 'j', 'e', 'c', 't', 'i', 'o', 'n',
                0,
                0
        };
        DataOutputStream output = new DataOutputStream(socket.getOutputStream());
        output.writeByte('E');
        output.writeInt(fields.length + Integer.BYTES);
        output.write(fields);
        output.flush();
    }

    private static void rejectSslRequest(Socket socket) throws IOException {
        DataInputStream input = new DataInputStream(socket.getInputStream());
        int length = input.readInt();
        int request = input.readInt();
        if (length != 8 || request != 80877103) {
            throw new IOException("driver did not send the PostgreSQL SSLRequest");
        }
        socket.getOutputStream().write('N');
        socket.getOutputStream().flush();
    }

    private static void failTlsHandshake(Socket socket) throws IOException {
        DataInputStream input = new DataInputStream(socket.getInputStream());
        int length = input.readInt();
        int request = input.readInt();
        if (length != 8 || request != 80877103) {
            throw new IOException("driver did not send the PostgreSQL SSLRequest");
        }
        socket.getOutputStream().write('S');
        socket.getOutputStream().flush();

        int contentType = input.readUnsignedByte();
        input.readUnsignedByte();
        input.readUnsignedByte();
        int recordLength = input.readUnsignedShort();
        input.readNBytes(recordLength);
        if (contentType != 22) {
            throw new IOException("driver did not start a TLS handshake");
        }
        socket.getOutputStream().write(new byte[]{21, 3, 3, 0, 2, 2, 40});
        socket.getOutputStream().flush();
    }

    @FunctionalInterface
    private interface SocketResponder {
        void respond(Socket socket) throws Exception;
    }
}