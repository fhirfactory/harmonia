/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.sql.SQLException;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;

/**
 * Governed point retrieval. The host creates this boundary per authenticated
 * session. A capture grant never substitutes for a read or disclosure grant.
 * No native record or supporting content enters the independent access ledger.
 */
public final class AuditHistory {
    /** These operations require independent scopes even for the same reader and event. */
    public enum Use { NATIVE_READ, SUMMARY_DISCLOSURE }

    /** Minimal derived projection. It cannot be mistaken for an authoritative R5 event. */
    public record Summary(UUID event, Instant recorded) {
        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Protected audit summary"; }
    }

    /** Resolve current session, target, purpose, compartments and exact projection through trusted facts. */
    @FunctionalInterface
    public interface Authority {
        /** Return the authenticated opaque principal only if this exact use is currently allowed. */
        Optional<UUID> permittedReader(UUID event, Use use);
    }

    private final PostgreSqlAuditEventStore reader;
    private final DataSource ledger;
    private final Authority authority;

    /** Supply a read-only event store and a separate insert-only ledger connection pool. */
    public AuditHistory(PostgreSqlAuditEventStore reader, DataSource ledger, Authority authority) {
        this.reader = Objects.requireNonNull(reader);
        this.ledger = Objects.requireNonNull(ledger);
        this.authority = Objects.requireNonNull(authority);
    }

    /** Release a verified native record only within the permitted historical read boundary. */
    public Optional<String> read(UUID event) {
        return retrieve(event, Use.NATIVE_READ, () -> reader.retrieveNativeAuditEvent(event));
    }

    /** Project only identity and authoritative recording time, with no payload or locator. */
    public Optional<Summary> discloseSummary(UUID event) {
        return retrieve(event, Use.SUMMARY_DISCLOSURE, () -> reader.retrieve(event)
                .map(parcel -> new Summary(event, parcel.getTimePersisted().orElseThrow())));
    }

    /**
     * Record the authorised access before releasing the result. An entry attests
     * to access by the service on behalf of the reader, never to receipt by the
     * caller. Missing, forbidden and unavailable records yield no information.
     */
    private <T> Optional<T> retrieve(UUID event, Use use, java.util.function.Supplier<Optional<T>> load) {
        try {
            var principal = authority.permittedReader(Objects.requireNonNull(event), use).orElseThrow();
            var result = load.get();
            if (result.isEmpty()) {
                return Optional.empty();
            }
            if (!reader.accessBudget().record(end -> append(event, use, principal, end))) {
                return Optional.empty();
            }
            return authority.permittedReader(event, use).filter(principal::equals).isPresent()
                    ? result : Optional.empty();
        } catch (RuntimeException unavailable) {
            return Optional.empty();
        }
    }

    /** Refuse late acquisition. An uncertain write may leave an access entry but never permits release. */
    private boolean append(UUID event, Use use, UUID principal, long end) {
        try (var connection = ledger.getConnection()) {
            int previous = connection.getNetworkTimeout();
            try {
                connection.setNetworkTimeout(Runnable::run, remaining(end));
                connection.setAutoCommit(false);
                try (var insert = connection.prepareStatement(
                        "INSERT INTO kleio.audit_access (access_id,event_id,reader_id,access_kind) VALUES (?,?,?,?)")) {
                    insert.setObject(1, UUID.randomUUID());
                    insert.setObject(2, event);
                    insert.setObject(3, principal);
                    insert.setString(4, use.name());
                    if (insert.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                    connection.setNetworkTimeout(Runnable::run, remaining(end));
                    connection.commit();
                    return true;
                } catch (SQLException failure) {
                    connection.rollback();
                    return false;
                }
            } finally {
                if (!connection.isClosed()) connection.setNetworkTimeout(Runnable::run, previous);
            }
        } catch (SQLException unavailable) {
            return false;
        }
    }

    /** JDBC interprets zero as unlimited. Reject exhausted sub-millisecond budgets. */
    private static int remaining(long end) throws SQLException {
        long millis = java.util.concurrent.TimeUnit.NANOSECONDS.toMillis(end - System.nanoTime());
        if (millis < 1) throw new java.sql.SQLTimeoutException();
        return Math.toIntExact(millis);
    }
}
