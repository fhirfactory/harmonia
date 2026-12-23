/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.security.cert.CertificateException;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeoutException;
import javax.net.ssl.SSLException;
import javax.sql.DataSource;
import org.postgresql.util.PSQLException;

/** Independently checks one configured PostgreSQL HA member without conflating connection loss and uncertainty. */
public final class PostgresMemberProbe {
    private final DataSource dataSource;

    /** Binds one probe to a member-specific PostgreSQL endpoint. */
    public PostgresMemberProbe(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
    }

    /** Performs a bounded, read-only connection check and preserves non-connectivity failures as indeterminate. */
    public Result probe() {
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement();
             var rows = statement.executeQuery("SELECT 1")) {
            return rows.next() && rows.getInt(1) == 1 ? Result.REACHABLE : Result.INDETERMINATE;
        } catch (SQLException failure) {
            return classify(failure);
        } catch (RuntimeException unavailable) {
            return Result.INDETERMINATE;
        }
    }

    private static Result classify(SQLException failure) {
        List<Throwable> failures = failureChain(failure);
        if (failures.stream().anyMatch(PostgresMemberProbe::isTimeout)) {
            return Result.INDETERMINATE;
        }
        if (failures.stream().anyMatch(PostgresMemberProbe::isTlsFailure)) {
            return Result.TLS_FAILED;
        }
        if (failures.stream().filter(SQLException.class::isInstance).map(SQLException.class::cast)
                .anyMatch(sql -> sql.getSQLState() != null && sql.getSQLState().startsWith("28"))) {
            return Result.AUTHENTICATION_FAILED;
        }
        if (failures.stream().anyMatch(PostgresMemberProbe::isServerRejection)
                || failures.stream().filter(SQLException.class::isInstance).map(SQLException.class::cast)
                .anyMatch(PostgresMemberProbe::isConnectionRejection)) {
            return Result.CONNECTION_REJECTED;
        }
        boolean connectionFailure = failures.stream().filter(SQLException.class::isInstance)
                .map(SQLException.class::cast)
                .anyMatch(sql -> sql.getSQLState() != null && sql.getSQLState().startsWith("08"));
        if (connectionFailure && failures.stream().anyMatch(ConnectException.class::isInstance)) {
            return Result.UNREACHABLE;
        }
        return Result.INDETERMINATE;
    }

    private static List<Throwable> failureChain(Throwable failure) {
        ArrayList<Throwable> failures = new ArrayList<>();
        Set<Throwable> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        ArrayDeque<Throwable> pending = new ArrayDeque<>();
        pending.add(failure);
        while (!pending.isEmpty()) {
            Throwable current = pending.removeFirst();
            if (!visited.add(current)) {
                continue;
            }
            failures.add(current);
            if (current.getCause() != null) {
                pending.addLast(current.getCause());
            }
            if (current instanceof SQLException sql && sql.getNextException() != null) {
                pending.addLast(sql.getNextException());
            }
        }
        return List.copyOf(failures);
    }

    private static boolean isTimeout(Throwable failure) {
        return failure instanceof SocketTimeoutException || failure instanceof TimeoutException
                || failure instanceof SQLException sql && ("HYT00".equals(sql.getSQLState())
                || "HYT01".equals(sql.getSQLState()));
    }

    private static boolean isTlsFailure(Throwable failure) {
        return failure instanceof SSLException || failure instanceof CertificateException;
    }

    private static boolean isServerRejection(Throwable failure) {
        return failure instanceof PSQLException postgres && postgres.getServerErrorMessage() != null;
    }

    private static boolean isConnectionRejection(SQLException failure) {
        String state = failure.getSQLState();
        return "08004".equals(state) || "08P01".equals(state) || "57P03".equals(state)
                || "53300".equals(state) || "3D000".equals(state);
    }

    /** Member-local connection observation used by Central's local-withholding and HA-pair-loss decision. */
    public enum Result {
        /** The member accepted a connection and successfully answered the read-only probe. */
        REACHABLE,
        /** A PostgreSQL connection failure includes a TCP connection-refused cause. */
        UNREACHABLE,
        /** The endpoint responded or explicitly rejected connection establishment. */
        CONNECTION_REJECTED,
        /** PostgreSQL returned an authentication or authorization SQLState in class {@code 28}. */
        AUTHENTICATION_FAILED,
        /** TLS negotiation or certificate verification failed. */
        TLS_FAILED,
        /** Available evidence cannot establish either reachability or loss. */
        INDETERMINATE
    }
}