/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.sql.DataSource;

/**
 * Creates JDBC fault adapters that preserve real PostgreSQL execution until the selected fault boundary.
 *
 * <p>These are not storage mocks: each adapter delegates to the live Testcontainers connection and changes only the
 * acknowledgement or statement observation named by a test, allowing transaction rollback and replay to be checked.</p>
 */
final class PostgreSqlAuditStoreFaultInjection {
    /** Test-only adapters are static and hold no mutable fault state. */
    private PostgreSqlAuditStoreFaultInjection() {
        throw new UnsupportedOperationException("PostgreSqlAuditStoreFaultInjection is a test fixture");
    }

    /** Wraps commit acknowledgement after PostgreSQL has completed the real commit. */
    static DataSource loseCommitAcknowledgement(DataSource delegate) {
        return wrapConnections(delegate, PostgreSqlAuditStoreFaultInjection::loseConnectionCommitAcknowledgement);
    }

    /** Rejects any Value-table prepared statement so metadata selection proves it does not fetch payload bytes. */
    static DataSource rejectValueReads(DataSource delegate) {
        return wrapConnections(delegate, PostgreSqlAuditStoreFaultInjection::withoutValueReads);
    }

    /** Executes the real Value INSERT, then injects a checked failure before the coordinator can commit. */
    static DataSource failAfterValueInsert(DataSource delegate) {
        return wrapConnections(delegate, PostgreSqlAuditStoreFaultInjection::failAfterValueInsert);
    }

    /** Adapts each acquired connection while leaving pool configuration and credentials untouched. */
    private static DataSource wrapConnections(DataSource delegate, ConnectionWrapper wrapper) {
        return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
                new Class<?>[] {DataSource.class}, (proxy, method, arguments) -> {
                    try {
                        Object result = method.invoke(delegate, arguments);
                        return "getConnection".equals(method.getName())
                                ? wrapper.wrap((Connection) result) : result;
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    /** Refuses Value SQL at preparation time while delegating all Context-only operations. */
    private static Connection withoutValueReads(Connection delegate) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class}, (proxy, method, arguments) -> {
                    if ("prepareStatement".equals(method.getName()) && arguments != null
                            && arguments.length > 0 && arguments[0] instanceof String sql
                            && sql.toLowerCase(java.util.Locale.ROOT).contains("audit_value")) {
                        throw new AssertionError("Metadata-only selection accessed Value storage");
                    }
                    try {
                        return method.invoke(delegate, arguments);
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    /**
     * Injects an exception only after PostgreSQL reports that the Value insert succeeded.
     *
     * <p>This places the failure after both uncommitted Context and Value rows exist, proving the coordinator's
     * rollback boundary rather than merely testing a failure before any Value row was written.</p>
     */
    private static Connection failAfterValueInsert(Connection delegate) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class}, (proxy, method, arguments) -> {
                    try {
                        Object result = method.invoke(delegate, arguments);
                        if ("prepareStatement".equals(method.getName()) && arguments != null
                                && arguments.length > 0 && arguments[0] instanceof String sql
                                && sql.toLowerCase(java.util.Locale.ROOT).contains("insert into kleio.audit_value")) {
                            PreparedStatement insertedValue = (PreparedStatement) result;
                            return Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                                    new Class<?>[] {PreparedStatement.class}, (statementProxy, statementMethod,
                                                                           statementArguments) -> {
                                        try {
                                            Object updateResult = statementMethod.invoke(insertedValue,
                                                    statementArguments);
                                            if ("executeUpdate".equals(statementMethod.getName())) {
                                                throw new SQLException("simulated failure after Value insert");
                                            }
                                            return updateResult;
                                        } catch (InvocationTargetException failure) {
                                            throw failure.getCause();
                                        }
                                    });
                        }
                        return result;
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    /** Delegates commit and then hides its acknowledgement to exercise indeterminate-commit reconciliation. */
    private static Connection loseConnectionCommitAcknowledgement(Connection delegate) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class}, (proxy, method, arguments) -> {
                    try {
                        Object result = method.invoke(delegate, arguments);
                        if ("commit".equals(method.getName())) {
                            throw new SQLException("simulated loss of commit acknowledgement");
                        }
                        return result;
                    } catch (InvocationTargetException failure) {
                        throw failure.getCause();
                    }
                });
    }

    /** Minimal adapter contract lets each fault remain local to the JDBC boundary it observes. */
    @FunctionalInterface
    private interface ConnectionWrapper {
        Connection wrap(Connection connection);
    }
}