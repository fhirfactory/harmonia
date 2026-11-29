/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;
import static net.fhirfactory.harmonia.experiment.iu.Stage2Service.Call;
import static net.fhirfactory.harmonia.experiment.iu.Wire.*;

/** Length-prefixed lab RPC over a persistent TCP socket with bounded frames and timeouts. */
final class Stage2Transport implements AutoCloseable {
    private static final int VERSION = 1;
    private static final int FRAME_LIMIT = 16 * 1024 * 1024;
    private final ServerSocket listener;
    private final ExecutorService workers = Executors.newCachedThreadPool();
    private final java.util.Set<Socket> sockets = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private final Stage2Service service;

    Stage2Transport(Stage2Service service) throws IOException {
        this.service = service;
        listener = new ServerSocket(0, 128, InetAddress.getByName("127.0.0.1"));
        Thread.ofPlatform().daemon().name("stage2-accept").start(this::accept);
    }

    int port() { return listener.getLocalPort(); }

    private void accept() {
        while (!listener.isClosed()) {
            try {
                Socket socket = listener.accept();
                sockets.add(socket);
                workers.execute(() -> serve(socket));
            } catch (IOException e) {
                if (!listener.isClosed()) { System.err.println("Stage 2 accept failed: " + e.getClass().getSimpleName()); }
            } catch (java.util.concurrent.RejectedExecutionException done) {
                return;
            }
        }
    }

    private void serve(Socket socket) {
        try (socket) {
            socket.setTcpNoDelay(true);
            socket.setSoTimeout(10000);
            DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            while (true) {
                byte[] bytes = readFrame(in);
                long start = System.nanoTime();
                Request request = decodeRequest(bytes);
                long decoded = System.nanoTime() - start;
                Reply reply = service.invoke(request);
                start = System.nanoTime();
                byte[] result = encodeReply(reply);
                long encoded = System.nanoTime() - start;
                // Fixed trailing fields allow reporting the encoding span without a second encoding pass.
                out.writeInt(result.length + 16);
                out.write(result);
                out.writeLong(decoded);
                out.writeLong(encoded);
                out.flush();
            }
        } catch (IOException | IllegalArgumentException done) {
            // A lost or invalid stream is closed. Clients never automatically replay the operation.
        } finally {
            sockets.remove(socket);
        }
    }

    /** Opens one connection per load worker. Requests on a connection remain strictly sequential. */
    static Stage2Service.Client connect(int port) throws IOException {
        return new Remote(port);
    }

    private static final class Remote implements Stage2Service.Client {
        private final Socket socket;
        private final DataInputStream input;
        private final DataOutputStream output;

        Remote(int port) throws IOException {
            socket = new Socket();
            try {
                socket.connect(new java.net.InetSocketAddress("127.0.0.1", port), 3000);
                socket.setTcpNoDelay(true);
                socket.setSoTimeout(6000);
                input = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
                output = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            } catch (IOException e) {
                close();
                throw e;
            }
        }

        @Override
        public Call request(Request request) {
            long start = System.nanoTime();
            byte[] bytes = encodeRequest(request);
            long encoding = System.nanoTime() - start;
            start = System.nanoTime();
            boolean attempted = false;
            try {
                attempted = true;
                output.writeInt(bytes.length);
                output.write(bytes);
                output.flush();
                byte[] returned = readFrame(input);
                long transport = System.nanoTime() - start;
                long decodeStart = System.nanoTime();
                Response response = decode(returned, in -> new Response(readReply(in), in.readLong(), in.readLong()));
                return new Call(response.reply(), encoding, System.nanoTime() - decodeStart, transport,
                        response.decoded(), response.encoded(), bytes.length + 4, returned.length + 4);
            } catch (IOException | IllegalArgumentException e) {
                close();
                boolean readOnly = switch (request.op()) {
                    case SELECT, FETCH, FETCH_BATCH, READ_RECORD, NOOP -> true;
                    default -> false;
                };
                Status failure = attempted && !readOnly ? Status.INDETERMINATE
                        : e instanceof SocketTimeoutException ? Status.TIMEOUT : Status.FAILED;
                return new Call(new Reply(failure, 0, List.of(), new Trace()), encoding, 0,
                        System.nanoTime() - start, 0, 0, 0, 0);
            }
        }

        @Override
        public void close() {
            try { socket.close(); } catch (IOException ignored) { /* Lab stream close. */ }
        }
    }

    private record Response(Reply reply, long decoded, long encoded) {}

    private static byte[] readFrame(DataInputStream input) throws IOException {
        int size = input.readInt();
        if (size <= 0 || size > FRAME_LIMIT) { throw new IOException("Invalid lab frame size"); }
        byte[] body = input.readNBytes(size);
        if (body.length != size) { throw new EOFException("Incomplete lab frame"); }
        return body;
    }

    private static byte[] encodeRequest(Request request) {
        return encode(out -> {
            out.writeByte(VERSION);
            out.writeByte(request.op().ordinal());
            writeUuid(out, request.key());
            out.writeLong(request.expected());
            writeRows(out, request.rows());
            out.writeInt(request.references().size());
            for (UUID id : request.references()) { writeUuid(out, id); }
        });
    }

    private static Request decodeRequest(byte[] bytes) {
        return decode(bytes, in -> {
            requireHeader(in, VERSION);
            Op op = readEnum(in, Op.values());
            UUID key = readUuid(in);
            long version = in.readLong();
            List<Row> rows = readRows(in);
            int count = count(in, MAX_ROWS);
            List<UUID> references = new ArrayList<>(count);
            for (int i = 0; i < count; i++) { references.add(readUuid(in)); }
            return new Request(op, key, version, rows, references);
        });
    }

    private static byte[] encodeReply(Reply reply) {
        return encode(out -> {
            out.writeByte(VERSION);
            out.writeByte(reply.status().ordinal());
            out.writeLong(reply.version());
            writeRows(out, reply.rows());
            Trace t = reply.trace();
            out.writeLong(t.validation);
            out.writeLong(t.acquire);
            out.writeLong(t.select);
            out.writeLong(t.insert);
            out.writeLong(t.update);
            out.writeLong(t.commit);
            out.writeLong(t.serviceWall);
            out.writeLong(t.cpu);
            out.writeLong(t.allocation);
            out.writeInt(t.statements);
            out.writeInt(t.transactions);
            out.writeInt(t.commits);
        });
    }

    private static Reply readReply(DataInputStream in) throws IOException {
        requireHeader(in, VERSION);
        Status status = readEnum(in, Status.values());
        long version = in.readLong();
        List<Row> rows = readRows(in);
        Trace t = new Trace();
        t.validation = in.readLong();
        t.acquire = in.readLong();
        t.select = in.readLong();
        t.insert = in.readLong();
        t.update = in.readLong();
        t.commit = in.readLong();
        t.serviceWall = in.readLong();
        t.cpu = in.readLong();
        t.allocation = in.readLong();
        t.statements = in.readInt();
        t.transactions = in.readInt();
        t.commits = in.readInt();
        return new Reply(status, version, rows, t);
    }

    private static <T> T readEnum(DataInputStream in, T[] values) throws IOException {
        int index = in.readUnsignedByte();
        if (index >= values.length) { throw new IOException("Unknown lab operation or outcome"); }
        return values[index];
    }

    private static void writeRows(DataOutputStream out, List<Row> rows) throws IOException {
        out.writeInt(rows.size());
        for (Row row : rows) {
            writeUuid(out, row.id());
            writeBytes(out, row.body(), MAX_BODY);
        }
    }

    private static List<Row> readRows(DataInputStream in) throws IOException {
        int count = count(in, MAX_ROWS);
        List<Row> rows = new ArrayList<>(count);
        for (int i = 0; i < count; i++) { rows.add(new Row(readUuid(in), readBytes(in, MAX_BODY))); }
        return rows;
    }

    @Override
    public void close() {
        try { listener.close(); } catch (IOException ignored) { /* Lab listener close. */ }
        for (Socket socket : sockets) {
            try { socket.close(); } catch (IOException ignored) { /* Lab stream close. */ }
        }
        workers.shutdownNow();
    }
}
