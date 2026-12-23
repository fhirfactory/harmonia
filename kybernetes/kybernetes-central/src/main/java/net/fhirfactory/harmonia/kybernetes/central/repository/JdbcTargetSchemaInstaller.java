/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Objects;

/**
 * Installs the Kybernetes-owned schema on the current writer. Statements are executed separately with auto-commit,
 * so a mid-file failure can leave a partially installed schema that a later start must reconcile.
 */
final class JdbcTargetSchemaInstaller {
    private static final int QUERY_TIMEOUT_SECONDS = 3;
    private final AuthoritativePostgres postgres;

    /**
     * Binds schema installation to the current PostgreSQL writer.
     *
     * @param postgres current writer boundary
     * @throws NullPointerException if {@code postgres} is null
     */
    JdbcTargetSchemaInstaller(AuthoritativePostgres postgres) {
        this.postgres = Objects.requireNonNull(postgres, "postgres");
    }

    /**
     * Executes each bounded DDL statement independently on the configured writer. The runtime database identity must
     * have the necessary DDL privileges when Central calls this method.
     *
     * @throws SQLException if a statement fails; earlier auto-committed statements are not rolled back
     * @throws IllegalStateException if the schema resource cannot be read
     */
    void install() throws SQLException {
        String schema = readSchema();
        try (Connection connection = postgres.openWriter(); Statement statement = connection.createStatement()) {
            connection.setAutoCommit(true);
            for (String command : schema.split(";")) {
                if (!command.isBlank()) {
                    statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                    statement.execute(command);
                }
            }
        }
    }

    /** Loads the bundled schema text without searching alternate filesystem locations. */
    private static String readSchema() {
        try (InputStream input = JdbcTargetSchemaInstaller.class.getResourceAsStream("schema.sql")) {
            if (input == null) {
                throw new IllegalStateException("Kybernetes database schema is missing");
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException failure) {
            throw new IllegalStateException("Kybernetes database schema could not be read", failure);
        }
    }
}