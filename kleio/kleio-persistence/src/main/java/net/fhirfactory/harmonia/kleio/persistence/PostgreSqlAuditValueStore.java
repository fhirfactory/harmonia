/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Owns the BYTEA Value row operations while leaving connection and transaction ownership to the store coordinator.
 *
 * <p>Each event has one independently identified Value row. The original octets are written once and are never
 * copied into Context columns or persisted FHIR documents. A payload digest supports exact replay verification;
 * the caller must commit or roll back this operation with the corresponding Context.</p>
 */
final class PostgreSqlAuditValueStore {
    /** Inserts the only persisted copy of captured Content octets and their independent integrity digest. */
    private static final String INSERT_VALUE_SQL = "INSERT INTO kleio.audit_value "
            + "(value_id, event_id, content_bytes, content_sha256) VALUES (?, ?, ?, ?)";

    /** Selects a Value only by its bound event identity; metadata-only queries never use this statement. */
    private static final String SELECT_VALUE_SQL = "SELECT value_id, event_id, content_bytes, content_sha256 "
            + "FROM kleio.audit_value WHERE event_id = ?";


    /** Prevents construction of a second persistence abstraction with no state. */
    PostgreSqlAuditValueStore() {
        // Stateless store operations are bound to the transaction supplied by the coordinator.
    }

    /**
     * Adds the exact inline bytes to the caller's open transaction.
     *
     * @param connection transaction shared with Context insertion
     * @param valueIdentifier identity assigned to this captured Value
     * @param eventIdentifier Context identity to which the Value is bound
     * @param payload exact source octets; an empty payload is valid
     * @throws SQLException when PostgreSQL rejects the write or the database boundary fails
     */
    void insert(Connection connection, UUID valueIdentifier, UUID eventIdentifier, byte[] payload)
            throws SQLException {
        Objects.requireNonNull(connection, "connection");
        Objects.requireNonNull(valueIdentifier, "valueIdentifier");
        Objects.requireNonNull(eventIdentifier, "eventIdentifier");
        byte[] exactBytes = Objects.requireNonNull(payload, "payload").clone();
        try (PreparedStatement statement = connection.prepareStatement(INSERT_VALUE_SQL)) {
            statement.setObject(1, valueIdentifier);
            statement.setObject(2, eventIdentifier);
            statement.setBytes(3, exactBytes);
            statement.setBytes(4, sha256(exactBytes));
            statement.executeUpdate();
        }
    }

    /**
     * Reads at most one Value row for an already selected Context.
     *
     * @param connection read transaction or connection
     * @param eventIdentifier Context identity whose exact Value is requested
     * @return the bound bytes and digest, or empty when no Value row exists
     * @throws SQLException when PostgreSQL cannot complete the read
     * @throws IllegalStateException when the schema violates its one-Value-per-event constraint
     */
    Optional<ValueRecord> find(Connection connection, UUID eventIdentifier) throws SQLException {
        Objects.requireNonNull(connection, "connection");
        Objects.requireNonNull(eventIdentifier, "eventIdentifier");
        try (PreparedStatement statement = connection.prepareStatement(SELECT_VALUE_SQL)) {
            statement.setObject(1, eventIdentifier);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                ValueRecord value = new ValueRecord(rows.getObject("value_id", UUID.class),
                        rows.getObject("event_id", UUID.class), rows.getBytes("content_bytes"),
                        rows.getBytes("content_sha256"));
                if (rows.next()) {
                    throw new IllegalStateException("The database returned duplicate Values for one event");
                }
                return Optional.of(value);
            }
        }
    }

    /** Compares the stored integrity hash with exact database bytes using constant-time digest comparison. */
    boolean matchesDigest(ValueRecord value) {
        Objects.requireNonNull(value, "value");
        return MessageDigest.isEqual(sha256(value.contentBytes()), value.contentDigest());
    }

    /** Computes the row digest without retaining or exposing it as mutable state. */
    private static byte[] sha256(byte[] payload) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(payload);
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("The Java runtime does not provide SHA-256", unavailable);
        }
    }

    /** Immutable defensive copy of the exact row returned by PostgreSQL. */
    record ValueRecord(UUID valueIdentifier, UUID eventIdentifier, byte[] contentBytes, byte[] contentDigest) {
        /** Validates row identity and prevents JDBC-owned byte arrays escaping the repository. */
        ValueRecord {
            Objects.requireNonNull(valueIdentifier, "valueIdentifier");
            Objects.requireNonNull(eventIdentifier, "eventIdentifier");
            contentBytes = Objects.requireNonNull(contentBytes, "contentBytes").clone();
            contentDigest = Objects.requireNonNull(contentDigest, "contentDigest").clone();
        }

        /** Returns a copy so callers cannot mutate the verified row after reading it. */
        @Override
        public byte[] contentBytes() {
            return contentBytes.clone();
        }

        /** Returns a copy so integrity evidence remains immutable. */
        @Override
        public byte[] contentDigest() {
            return contentDigest.clone();
        }
    }
}