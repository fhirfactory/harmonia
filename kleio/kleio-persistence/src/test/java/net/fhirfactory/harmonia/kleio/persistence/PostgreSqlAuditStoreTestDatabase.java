/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.UUID;
import javax.sql.DataSource;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Owns the real PostgreSQL fixture used by Kleio persistence integration tests.
 *
 * <p>The administrator pool is reserved for schema setup, direct invariant checks, and controlled corruption
 * fixtures. Store operations use a least-privilege writer role so tests exercise actual PostgreSQL permissions.</p>
 */
final class PostgreSqlAuditStoreTestDatabase {
    /** Dedicated database image keeps PostgreSQL syntax and transaction behavior in the test, not a mock. */
    private static final String IMAGE = "postgres:16-alpine";

    /** Tables intentionally exposed to safe count queries in integration assertions. */
    private static final Set<String> COUNTABLE_TABLES = Set.of("kleio.audit_context", "kleio.audit_value");

    /** Running disposable PostgreSQL instance shared by this test class. */
    static PostgreSQLContainer database;

    /** Owner credentials permit schema creation and controlled corruption tests only. */
    static DataSource administratorDataSource;

    /** Least-privilege runtime credentials used by the persistence implementation under test. */
    static DataSource dataSource;
    /** Read-only and insert-only identities exercise independent grants. */
    static DataSource readerDataSource;
    static DataSource ledgerDataSource;

    /** Utility fixture has only static lifecycle and assertion operations. */
    private PostgreSqlAuditStoreTestDatabase() {
        throw new UnsupportedOperationException("PostgreSqlAuditStoreTestDatabase is a test fixture");
    }

    /** Starts PostgreSQL, installs the schema and creates the runtime writer account before tests run. */
    static void start() throws Exception {
        database = new PostgreSQLContainer(IMAGE);
        database.withStartupTimeout(java.time.Duration.ofMinutes(2));
        database.start();
        administratorDataSource = dataSource(database.getUsername(), database.getPassword());
        verifyLegacySchemaRejection(administratorDataSource);
        verifyIncompatibleContextShapeRejection(administratorDataSource);
        applySchema(administratorDataSource);
        applySchema(administratorDataSource);
        createWriterRole(administratorDataSource);
        readerDataSource = dataSource("kleio_reader", "reader-test");
        ledgerDataSource = dataSource("kleio_history", "history-test");
        dataSource = dataSource("kleio_test_writer", "kleio-test-writer-password");
    }

    /** Stops the disposable database after all assertions have completed. */
    static void stop() {
        if (database != null) {
            database.stop();
        }
    }

    /**
     * Asserts an expected PostgreSQL error from a mutation attempt.
     *
     * @param source administrator or runtime writer pool
     * @param sql fixed test SQL targeting a known table and event
     * @param expectedState expected SQLSTATE for trigger, privilege, or relational rejection
     */
    static void assertMutationRejected(DataSource source, String sql, String expectedState) throws SQLException {
        try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
            SQLException failure = assertThrows(SQLException.class, () -> statement.execute(sql));
            assertEquals(expectedState, failure.getSQLState(), sql);
        }
    }

    /**
     * Confirms that Context binds exactly one Value row containing the expected raw bytes.
     *
     * @param identifier stable event identity
     * @param expected exact source payload bytes
     */
    static void assertStoredValueIsExactAndUnique(UUID identifier, byte[] expected) throws SQLException {
        try (Connection connection = administratorDataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT c.value_id AS context_value_id, "
                     + "v.value_id AS value_value_id, v.content_bytes FROM kleio.audit_context c "
                     + "JOIN kleio.audit_value v ON v.event_id = c.event_id AND v.value_id = c.value_id "
                     + "WHERE c.event_id = ?")) {
            statement.setObject(1, identifier);
            try (ResultSet rows = statement.executeQuery()) {
                assertTrue(rows.next());
                assertEquals(rows.getObject("context_value_id", UUID.class),
                        rows.getObject("value_value_id", UUID.class));
                assertArrayEquals(expected, rows.getBytes("content_bytes"));
                assertTrue(!rows.next(), "one event must bind exactly one Value row");
            }
        }
        assertEquals(1, rowCount("kleio.audit_value", identifier));
    }

    /**
     * Counts rows only in explicitly allow-listed Context or Value tables.
     *
     * @param table one of the two test-approved table names
     * @param identifier event identity to count
     * @return matching row count
     */
    static int rowCount(String table, UUID identifier) {
        if (!COUNTABLE_TABLES.contains(table)) {
            throw new IllegalArgumentException("Unsupported test table");
        }
        try (Connection connection = administratorDataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM " + table
                     + " WHERE event_id = ?")) {
            statement.setObject(1, identifier);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("PostgreSQL did not return a row count");
                }
                return rows.getInt(1);
            }
        } catch (SQLException failure) {
            throw new IllegalStateException("Test database query failed", failure);
        }
    }

    /** Reads the current Value identity for a controlled binding-substitution fixture. */
    static UUID valueIdentifier(UUID eventIdentifier) throws SQLException {
        try (Connection connection = administratorDataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT value_id FROM kleio.audit_value WHERE event_id = ?")) {
            statement.setObject(1, eventIdentifier);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("Expected Value row is absent");
                }
                return rows.getObject(1, UUID.class);
            }
        }
    }

    /** Updates one Context binding only while the controlled test has disabled immutability and its foreign key. */
    static void updateContextValue(java.sql.Statement statement, UUID eventIdentifier, UUID valueIdentifier)
            throws SQLException {
        statement.executeUpdate("UPDATE kleio.audit_context SET value_id = '" + valueIdentifier
                + "' WHERE event_id = '" + eventIdentifier + "'");
    }

    /** Loads and executes the maintained schema as the PostgreSQL owner. */
    private static void applySchema(DataSource source) throws SQLException, IOException {
        try (var input = PostgreSqlAuditEventStoreIntegrationTest.class.getResourceAsStream(
                "/db/kleio-audit-schema.sql")) {
            if (input == null) {
                throw new IOException("Kleio audit schema resource is missing");
            }
            String schema = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
                statement.execute(schema);
            }
        }
    }

    /** Creates the runtime principal with only schema usage plus required table-level select/insert privileges. */
    private static void createWriterRole(DataSource source) throws SQLException {
        try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
            statement.execute("CREATE ROLE kleio_test_writer LOGIN PASSWORD 'kleio-test-writer-password'");
            statement.execute("CREATE ROLE kleio_reader LOGIN PASSWORD 'reader-test'");
            statement.execute("CREATE ROLE kleio_history LOGIN PASSWORD 'history-test'");
            statement.execute("GRANT USAGE ON SCHEMA kleio TO kleio_test_writer, kleio_reader, kleio_history");
            statement.execute("GRANT INSERT (access_id,event_id,reader_id,access_kind) ON kleio.audit_access TO kleio_history");
            statement.execute("GRANT SELECT ON kleio.audit_context, kleio.audit_value, "
                    + "kleio.audit_context_route, kleio.audit_context_security, kleio.audit_context_source_label "
                    + "TO kleio_reader");
            statement.execute("GRANT SELECT, INSERT ON kleio.audit_context, kleio.audit_value, "
                    + "kleio.audit_context_route, kleio.audit_context_security, kleio.audit_context_source_label "
                    + "TO kleio_test_writer");
        }
    }

    /**
     * Proves an existing pre-release audit table is preserved and rejected before any new schema is installed.
     *
     * @param source owner connection to the disposable test database
     * @throws SQLException when setup, rejection verification or bounded cleanup fails
     * @throws IOException when the maintained schema resource cannot be read
     */
    private static void verifyLegacySchemaRejection(DataSource source) throws SQLException, IOException {
        UUID sentinel = UUID.fromString("aead2394-a071-4824-bd97-1827b1145a92");
        try {
            try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
                statement.execute("CREATE SCHEMA kleio");
                statement.execute("CREATE TABLE kleio.audit_event (event_id UUID PRIMARY KEY)");
                statement.execute("INSERT INTO kleio.audit_event (event_id) VALUES ('" + sentinel + "')");
            }
            SQLException incompatible = org.junit.jupiter.api.Assertions.assertThrows(SQLException.class,
                    () -> applySchema(source));
            assertTrue(incompatible.getMessage().contains("incompatible legacy Kleio audit_event table"));
            try (Connection connection = source.getConnection(); var statement = connection.createStatement();
                 ResultSet rows = statement.executeQuery("SELECT event_id FROM kleio.audit_event")) {
                assertTrue(rows.next());
                assertEquals(sentinel, rows.getObject(1, UUID.class));
                assertTrue(!rows.next());
            }
            try (Connection connection = source.getConnection(); var statement = connection.createStatement();
                 ResultSet rows = statement.executeQuery("SELECT to_regclass('kleio.audit_context') IS NULL")) {
                assertTrue(rows.next() && rows.getBoolean(1), "incompatible schema preflight must precede new DDL");
            }
        } finally {
            try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
                statement.execute("DROP SCHEMA IF EXISTS kleio CASCADE");
            }
        }
    }

    /**
     * Proves an existing same-named Context table with a wrong column type is not silently accepted by IF NOT EXISTS.
     *
     * @param source owner connection to the disposable test database
     * @throws SQLException when setup, rejection verification or bounded cleanup fails
     * @throws IOException when the maintained schema resource cannot be read
     */
    private static void verifyIncompatibleContextShapeRejection(DataSource source) throws SQLException, IOException {
        try {
            try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
                statement.execute("CREATE SCHEMA kleio");
                statement.execute("CREATE TABLE kleio.audit_context (event_id UUID PRIMARY KEY, value_id TEXT)");
            }
            SQLException incompatible = org.junit.jupiter.api.Assertions.assertThrows(SQLException.class,
                    () -> applySchema(source));
            assertTrue(incompatible.getMessage().contains("incompatible existing Kleio audit schema column"));
            try (Connection connection = source.getConnection(); var statement = connection.createStatement();
                 ResultSet rows = statement.executeQuery("SELECT to_regclass('kleio.audit_value') IS NULL")) {
                assertTrue(rows.next() && rows.getBoolean(1), "column preflight must precede new-table creation");
            }
        } finally {
            try (Connection connection = source.getConnection(); var statement = connection.createStatement()) {
                statement.execute("DROP SCHEMA IF EXISTS kleio CASCADE");
            }
        }
    }

    /** Constructs a bounded-timeout JDBC pool for either test principal. */
    private static DataSource dataSource(String username, String password) {
        PGSimpleDataSource postgres = new PGSimpleDataSource();
        postgres.setURL(database.getJdbcUrl());
        postgres.setUser(username);
        postgres.setPassword(password);
        postgres.setConnectTimeout(5);
        postgres.setSocketTimeout(10);
        return postgres;
    }
}