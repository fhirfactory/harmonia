/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.experiment.iu;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

import static net.fhirfactory.harmonia.experiment.iu.Stage2Protocol.*;

/** Dedicated lab JDBC operations. Document identities never select a globally current IU. */
final class Stage2Database implements AutoCloseable {
    private static final String DATABASE = "harmonia_stage2";
    private final ArrayBlockingQueue<Connection> available;
    private final List<Connection> connections = new ArrayList<>();

    /** All measured paths use the same fixed pool size and settings. */
    Stage2Database(int size) throws SQLException {
        available = new ArrayBlockingQueue<>(size);
        try {
            for (int i = 0; i < size; i++) {
                Connection connection = connect(DATABASE, "stage2-worker");
                connections.add(connection);
                connection.setAutoCommit(false);
                available.add(connection);
            }
        } catch (SQLException e) {
            close();
            throw e;
        }
    }

    /** Configuration is confined to the disposable loopback database created by the lab. */
    private static Connection connect(String database, String application) throws SQLException {
        int port = Integer.parseInt(System.getenv().getOrDefault("STAGE2_PG_PORT", "55432"));
        Properties configuration = new Properties();
        configuration.setProperty("user", "stage2");
        configuration.setProperty("password", System.getenv().getOrDefault("STAGE2_PG_PASSWORD", ""));
        configuration.setProperty("ApplicationName", application);
        configuration.setProperty("connectTimeout", "3");
        configuration.setProperty("socketTimeout", "5");
        configuration.setProperty("options", "-c statement_timeout=2500 -c lock_timeout=2000");
        return DriverManager.getConnection("jdbc:postgresql://127.0.0.1:" + port + "/" + database, configuration);
    }

    static Connection observer() throws SQLException {
        return connect(DATABASE, "stage2-observer");
    }

    /** Seeds the comparator and its immutable initial history in one transaction. */
    static void seedRecord(Connection connection, Row row) throws SQLException {
        connection.setAutoCommit(false);
        try {
            putSeed(connection, "heads", row);
            putSeed(connection, "history", row);
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private static void putSeed(Connection connection, String table, Row row) throws SQLException {
        try (var query = connection.prepareStatement("INSERT INTO " + table + " VALUES (?, 0, ?)")) {
            query.setObject(1, row.id());
            query.setBytes(2, row.body());
            query.executeUpdate();
        }
    }

    /** One request may contain two independent local transactions for the atomicity experiment. */
    Reply execute(Request request, Trace trace) {
        if (request.op() == Op.NOOP) {
            return new Reply(Status.OK, 0, List.of(), trace);
        }
        if (request.op() == Op.APPEND_SEQUENTIAL) {
            for (Row row : request.rows()) {
                Reply result = transaction(Request.append(Op.APPEND, List.of(row)), trace);
                if (result.status() != Status.LOCAL_COMMIT) {
                    Status status = trace.commits > 0 && result.status() != Status.INDETERMINATE
                            ? Status.PARTIAL_LOCAL : result.status();
                    return new Reply(status, 0, List.of(), trace);
                }
            }
            return new Reply(Status.LOCAL_COMMIT, 0, List.of(), trace);
        }
        return transaction(request, trace);
    }

    private Reply transaction(Request request, Trace trace) {
        Connection connection = null;
        boolean committing = false;
        try {
            long started = System.nanoTime();
            connection = available.poll(3, TimeUnit.SECONDS);
            trace.acquire += System.nanoTime() - started;
            if (connection == null) {
                return new Reply(Status.TIMEOUT, 0, List.of(), trace);
            }
            trace.transactions++;
            Reply result = run(connection, request, trace);
            if (result.status() == Status.CONFLICT || result.status() == Status.MISSING) {
                connection.rollback();
                return result;
            }
            committing = true;
            long then = System.nanoTime();
            try {
                connection.commit();
                trace.commits++;
            } finally {
                trace.commit += System.nanoTime() - then;
            }
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Reply(Status.TIMEOUT, 0, List.of(), trace);
        } catch (SQLException e) {
            if (connection != null && !rollback(connection)) {
                connection = null;
            }
            Status failure = committing ? Status.INDETERMINATE : switch (String.valueOf(e.getSQLState())) {
                case "23505" -> Status.CONFLICT;
                case "57014", "55P03" -> Status.TIMEOUT;
                default -> Status.FAILED;
            };
            return new Reply(failure, 0, List.of(), trace);
        } finally {
            if (connection != null) {
                available.add(connection);
            }
        }
    }

    private static boolean rollback(Connection connection) {
        try {
            connection.rollback();
            return true;
        } catch (SQLException unusable) {
            try { connection.close(); } catch (SQLException ignored) { /* The session is discarded. */ }
            return false;
        }
    }

    private static Reply run(Connection connection, Request request, Trace trace) throws SQLException {
        return switch (request.op()) {
            case SELECT -> readOne(connection, "SELECT 0, body FROM primitive WHERE id=?", request.key(), trace);
            case READ_RECORD -> readOne(connection, "SELECT version, body FROM heads WHERE id=?", request.key(), trace);
            case INSERT -> {
                insert(connection, "INSERT INTO primitive VALUES (?, ?)", request.rows().getFirst(), trace);
                yield new Reply(Status.LOCAL_COMMIT, 0, List.of(), trace);
            }
            case UPDATE, WRITE_READ -> {
                int updated = updatePrimitive(connection, request.rows().getFirst(), trace);
                if (updated == 0) {
                    yield new Reply(Status.MISSING, 0, List.of(), trace);
                }
                List<Row> rows = request.op() == Op.WRITE_READ
                        ? readOne(connection, "SELECT 0, body FROM primitive WHERE id=?", request.key(), trace).rows()
                        : List.of();
                yield new Reply(Status.LOCAL_COMMIT, 0, rows, trace);
            }
            case APPEND -> {
                for (Row row : request.rows()) {
                    insert(connection, "INSERT INTO documents VALUES (?, ?)", row, trace);
                }
                yield new Reply(Status.LOCAL_COMMIT, 0, List.of(), trace);
            }
            case FETCH -> fetch(connection, request.references(), trace);
            case FETCH_BATCH -> batch(connection, request.references(), trace);
            case ADVANCE_RECORD -> advance(connection, request, trace);
            default -> throw new IllegalArgumentException("Operation has no SQL transaction");
        };
    }

    private static Reply readOne(Connection c, String sql, UUID id, Trace t) throws SQLException {
        long start = System.nanoTime();
        t.statements++;
        try (PreparedStatement q = c.prepareStatement(sql)) {
            q.setObject(1, id);
            try (ResultSet rs = q.executeQuery()) {
                return rs.next() ? new Reply(Status.OK, rs.getLong(1), List.of(new Row(id, rs.getBytes(2))), t)
                        : new Reply(Status.MISSING, 0, List.of(), t);
            }
        } finally {
            t.select += System.nanoTime() - start;
        }
    }

    private static Reply fetch(Connection c, List<UUID> refs, Trace t) throws SQLException {
        List<Row> output = new ArrayList<>(refs.size());
        for (UUID id : refs) {
            Reply row = readOne(c, "SELECT 0, body FROM documents WHERE id=?", id, t);
            if (row.status() != Status.OK) { return row; }
            output.add(row.rows().getFirst());
        }
        return new Reply(Status.OK, 0, output, t);
    }

    private static Reply batch(Connection c, List<UUID> refs, Trace t) throws SQLException {
        long start = System.nanoTime();
        t.statements++;
        var ids = c.createArrayOf("uuid", refs.toArray(UUID[]::new));
        try (var q = c.prepareStatement("SELECT id, body FROM documents WHERE id=ANY (?)")) {
            q.setArray(1, ids);
            Map<UUID, byte[]> rows = new HashMap<>();
            try (var result = q.executeQuery()) {
                while (result.next()) {
                    rows.put(result.getObject(1, UUID.class), result.getBytes(2));
                }
            }
            List<Row> ordered = new ArrayList<>(refs.size());
            for (UUID id : refs) {
                byte[] body = rows.get(id);
                if (body == null) {
                    return new Reply(Status.MISSING, 0, List.of(), t);
                }
                ordered.add(new Row(id, body));
            }
            return new Reply(Status.OK, 0, ordered, t);
        } finally {
            ids.free();
            t.select += System.nanoTime() - start;
        }
    }

    private static void insert(Connection c, String sql, Row row, Trace t) throws SQLException {
        long start = System.nanoTime();
        t.statements++;
        try (var q = c.prepareStatement(sql)) {
            q.setObject(1, row.id());
            q.setBytes(2, row.body());
            q.executeUpdate();
        } finally {
            t.insert += System.nanoTime() - start;
        }
    }

    private static int updatePrimitive(Connection c, Row row, Trace t) throws SQLException {
        long start = System.nanoTime();
        t.statements++;
        try (var q = c.prepareStatement("UPDATE primitive SET body=? WHERE id=?")) {
            q.setBytes(1, row.body());
            q.setObject(2, row.id());
            return q.executeUpdate();
        } finally {
            t.update += System.nanoTime() - start;
        }
    }

    /** The comparator publishes its SQL version and immutable history in one transaction. */
    private static Reply advance(Connection c, Request r, Trace t) throws SQLException {
        Row row = r.rows().getFirst();
        long next = Math.incrementExact(r.expected());
        long start = System.nanoTime();
        t.statements++;
        try (var q = c.prepareStatement("UPDATE heads SET version=?, body=? WHERE id=? AND version=?")) {
            q.setLong(1, next);
            q.setBytes(2, row.body());
            q.setObject(3, r.key());
            q.setLong(4, r.expected());
            if (q.executeUpdate() == 0) {
                return new Reply(Status.CONFLICT, r.expected(), List.of(), t);
            }
        } finally {
            t.update += System.nanoTime() - start;
        }
        start = System.nanoTime();
        t.statements++;
        try (var q = c.prepareStatement("INSERT INTO history VALUES (?, ?, ?)")) {
            q.setObject(1, r.key());
            q.setLong(2, next);
            q.setBytes(3, row.body());
            q.executeUpdate();
        } finally {
            t.insert += System.nanoTime() - start;
        }
        return new Reply(Status.LOCAL_COMMIT, next, List.of(), t);
    }

    @Override
    public void close() {
        for (Connection connection : connections) {
            try { connection.close(); } catch (SQLException ignored) { /* Lab shutdown. */ }
        }
    }
}
