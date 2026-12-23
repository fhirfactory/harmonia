/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Proves commit-reply loss is replayed as a duplicate-tolerant row in the storage-sequence keyed schema, while each
 * attempt outcome remains separately preserved. The fixture models table semantics only; it is not PostgreSQL evidence.
 */
class LogCentralDuplicateReplayTest {
    private static final UUID NODE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final Instant NOW = Instant.parse("2026-12-10T12:00:00.123456789Z");
    private final BlockingQueue<PersistenceAttempt> attempts = new LinkedBlockingQueue<>();
    private LogCentralPersistenceService persistence;

    @AfterEach
    void tearDown() {
        if (persistence != null) {
            persistence.close();
        }
    }

    @Test
    void lostCommitReplyIsReplayedAsADuplicateTolerantRowWithoutRewritingTheUncertainAttempt() throws Exception {
        IdempotentDataSource dataSource = new IdempotentDataSource();
        persistence = new LogCentralPersistenceService(dataSource, 1, 1, 1, Duration.ofMillis(2),
                Clock.fixed(NOW, ZoneOffset.UTC), attempts::add, (evidence, state) -> java.util.Optional.empty());
        persistence.start();
        LogEvent event = new LogEventFactory(NODE_ID, Clock.fixed(NOW, ZoneOffset.UTC)).create(LogSeverity.ERROR,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        assertTrue(TestSatelliteAttestations.admit(persistence, event));
        PersistenceAttempt uncertain = attempts.poll(2, TimeUnit.SECONDS);
        PersistenceAttempt replay = attempts.poll(2, TimeUnit.SECONDS);

        assertNotNull(uncertain);
        assertNotNull(replay);
        assertEquals(DeliveryOutcome.INDETERMINATE, uncertain.outcome());
        assertEquals(DeliveryOutcome.COMMITTED, replay.outcome());
        assertEquals(event.eventId(), uncertain.eventId());
        assertEquals(uncertain.eventId(), replay.eventId());
        assertTrue(replay.attemptNumber() > uncertain.attemptNumber());
        assertEquals(2, dataSource.rows.size());
        assertTrue(dataSource.rows.stream().allMatch(row -> row.eventId().equals(event.eventId())));
        assertTrue(dataSource.rows.stream().allMatch(row -> row.sourceSignature().length == 64
                && row.sourceSignatureFormat() == 3 && row.sourceProvenance().equals("SIGNED")));
        assertEquals(2, dataSource.insertExecutions.get());
        assertEquals(2, dataSource.commitCalls.get());
        awaitPendingCount(0);
        assertEquals(0, persistence.pendingCount());
    }

    private static final class IdempotentDataSource implements DataSource {
        private final List<StoredEvent> rows = new CopyOnWriteArrayList<>();
        private final AtomicInteger insertExecutions = new AtomicInteger();
        private final AtomicInteger commitCalls = new AtomicInteger();

        @Override
        public Connection getConnection() {
            return proxy(Connection.class, (proxy, method, arguments) -> switch (method.getName()) {
                case "setAutoCommit", "close", "rollback" -> null;
                case "prepareStatement" -> statement((String) arguments[0]);
                case "commit" -> {
                    if (commitCalls.incrementAndGet() == 1) {
                        throw new SQLException("simulated committed transaction with lost reply");
                    }
                    yield null;
                }
                case "isClosed" -> false;
                case "getAutoCommit" -> false;
                default -> defaultValue(method.getReturnType());
            });
        }

        private PreparedStatement statement(String sql) {
            Map<Integer, Object> values = new HashMap<>();
            List<Map<Integer, Object>> batch = new ArrayList<>();
            if (sql.startsWith("INSERT")) {
                return proxy(PreparedStatement.class, (proxy, method, arguments) -> switch (method.getName()) {
                    case "setObject", "setTimestamp", "setString", "setBytes", "setInt" -> {
                        values.put((Integer) arguments[0], arguments[1]);
                        yield null;
                    }
                    case "addBatch" -> {
                        batch.add(Map.copyOf(values));
                        yield null;
                    }
                    case "executeBatch" -> {
                        insertExecutions.incrementAndGet();
                        int[] counts = new int[batch.size()];
                        for (int index = 0; index < batch.size(); index++) {
                            rows.add(StoredEvent.from(batch.get(index)));
                            counts[index] = 1;
                        }
                        yield counts;
                    }
                    case "close" -> null;
                    default -> defaultValue(method.getReturnType());
                });
            }
            throw new IllegalStateException("least-privilege writer fixture accepts only INSERT statements");
        }

        @Override
        public Connection getConnection(String username, String password) {
            return getConnection();
        }

        @Override
        public PrintWriter getLogWriter() {
            return null;
        }

        @Override
        public void setLogWriter(PrintWriter out) {
        }

        @Override
        public void setLoginTimeout(int seconds) {
        }

        @Override
        public int getLoginTimeout() {
            return 0;
        }

        @Override
        public Logger getParentLogger() {
            return Logger.getGlobal();
        }

        @Override
        public <T> T unwrap(Class<T> iface) throws SQLException {
            throw new SQLException("not a wrapped object");
        }

        @Override
        public boolean isWrapperFor(Class<?> iface) {
            return false;
        }

        private static <T> T proxy(Class<T> type, InvocationHandler handler) {
            return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
        }

        private static Object defaultValue(Class<?> type) {
            if (!type.isPrimitive() || type == void.class) {
                return null;
            }
            if (type == boolean.class) {
                return false;
            }
            if (type == int.class) {
                return 0;
            }
            if (type == long.class) {
                return 0L;
            }
            return null;
        }
    }

    private void awaitPendingCount(int expected) throws InterruptedException, TimeoutException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (System.nanoTime() < deadline) {
            if (persistence.pendingCount() == expected) {
                return;
            }
            Thread.sleep(2);
        }
        throw new TimeoutException("duplicate replay did not release its pending capacity");
    }

    private record StoredEvent(UUID eventId, UUID originatingNodeId, Instant occurredAt, String severity,
                               String component, String operation, String classification, byte[] sourceSignature,
                               int sourceSignatureFormat, String sourceProvenance) {
        private static StoredEvent from(Map<Integer, Object> values) {
            return new StoredEvent((UUID) values.get(1), (UUID) values.get(2),
                    ((OffsetDateTime) values.get(3)).toInstant(), (String) values.get(4), (String) values.get(5),
                    (String) values.get(6), (String) values.get(7), (byte[]) values.get(8),
                    (Integer) values.get(9), (String) values.get(10));
        }
    }
}