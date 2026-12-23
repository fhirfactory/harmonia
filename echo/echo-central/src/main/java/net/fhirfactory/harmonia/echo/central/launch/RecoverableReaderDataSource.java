/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.launch;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;
import javax.sql.DataSource;
import org.postgresql.ds.PGSimpleDataSource;

/** Read-only Retrieval source that can verify and atomically replace its file-backed credential without restart. */
public final class RecoverableReaderDataSource implements DataSource {
    private final AtomicReference<PGSimpleDataSource> delegate;
    private final CredentialLoader credentialLoader;
    private final AtomicBoolean functional = new AtomicBoolean();
    private final AtomicBoolean credentialRejected = new AtomicBoolean();

    /** Installs the current reader credential and its existing owner-controlled reload operation. */
    public RecoverableReaderDataSource(PGSimpleDataSource initial, CredentialLoader credentialLoader) {
        this.delegate = new AtomicReference<>(Objects.requireNonNull(initial, "initial"));
        this.credentialLoader = Objects.requireNonNull(credentialLoader, "credentialLoader");
    }

    /** Proves the configured reader can log in before optional management and HTTP services start. */
    public void verifyLogin() throws SQLException {
        try (Connection ignored = delegate.get().getConnection()) {
            functional.set(true);
            credentialRejected.set(false);
        } catch (SQLException unavailable) {
            recordFailure(unavailable);
            throw safeFailure(unavailable);
        }
    }

    /** Re-reads the existing secret file, proves the replacement credential, then swaps the live reader atomically. */
    public void refreshCredential() throws Exception {
        PGSimpleDataSource replacement;
        try {
            replacement = Objects.requireNonNull(credentialLoader.load(), "refreshed reader DataSource");
        } catch (Exception unavailable) {
            functional.set(false);
            credentialRejected.set(false);
            throw new SQLException("Retrieval reader credential refresh is unavailable");
        }
        try (Connection ignored = replacement.getConnection()) {
            delegate.set(replacement);
            functional.set(true);
            credentialRejected.set(false);
        } catch (SQLException unavailable) {
            recordFailure(unavailable);
            throw safeFailure(unavailable);
        }
    }

    /** Exposes only the last bounded login/connection outcome to the in-process viewer lifecycle. */
    public boolean functional() {
        return functional.get();
    }

    /** Distinguishes configured credential rejection from other bounded reader availability failures. */
    public boolean credentialRejected() {
        return credentialRejected.get();
    }

    @Override
    public Connection getConnection() throws SQLException {
        try {
            Connection connection = delegate.get().getConnection();
            return connection;
        } catch (SQLException unavailable) {
            recordFailure(unavailable);
            throw safeFailure(unavailable);
        }
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        throw new SQLFeatureNotSupportedException("Retrieval reader credential overrides are not permitted");
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
        return delegate.get().getLogWriter();
    }

    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
        delegate.get().setLogWriter(out);
    }

    @Override
    public void setLoginTimeout(int seconds) throws SQLException {
        delegate.get().setLoginTimeout(seconds);
    }

    @Override
    public int getLoginTimeout() throws SQLException {
        return delegate.get().getLoginTimeout();
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return delegate.get().getParentLogger();
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return iface.cast(this);
        }
        return delegate.get().unwrap(iface);
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return iface.isInstance(this) || delegate.get().isWrapperFor(iface);
    }

    private void recordFailure(SQLException failure) {
        functional.set(false);
        credentialRejected.set(isCredentialRejection(failure));
    }

    private static boolean isCredentialRejection(SQLException failure) {
        for (SQLException current = failure; current != null; current = current.getNextException()) {
            String state = current.getSQLState();
            if (state != null && state.startsWith("28")) {
                return true;
            }
        }
        return false;
    }

    private static SQLException safeFailure(SQLException failure) {
        String state = isCredentialRejection(failure) ? "28000" : "08001";
        return new SQLException("Retrieval reader connection is unavailable", state);
    }

    /** Existing owner-authorised mechanism for rebuilding the reader from its current protected credential file. */
    @FunctionalInterface
    public interface CredentialLoader {
        /** Loads the configured PostgreSQL reader without exposing its secret value. */
        PGSimpleDataSource load() throws Exception;
    }
}