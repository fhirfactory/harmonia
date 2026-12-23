/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;

/** Real-PostgreSQL fault adapters for commit durability and operation-ID reconciliation scenarios. */
final class RepositoryCommitFailurePlan {
    private RepositoryCommitFailurePlan() {
    }

    /**
     * Exercises lost acknowledgement, pre-commit failure and both unresolved lookup windows against a live store.
     *
     * @param database authoritative live PostgreSQL DataSource
     * @param codec canonical repository encoder
     * @param expectedHead current confirmed revision before the fault cases
     * @param lostAcknowledgementCandidate candidate committed before an injected acknowledgement loss
     * @param preCommitCandidate candidate whose revision-row insert is rejected
     * @param committedLookupUnavailableCandidate candidate committed while reconciliation reads fail
     * @param uncommittedLookupUnavailableCandidate candidate rejected before commit while reconciliation reads fail
     * @return confirmed last head after resolving each known and uncertain outcome through the base DataSource
     */
    static RepositoryRevision execute(DataSource database, PolicyRepositoryCodec codec, long expectedHead,
                                      PolicyRepositoryContent lostAcknowledgementCandidate,
                                      PolicyRepositoryContent preCommitCandidate,
                                      PolicyRepositoryContent committedLookupUnavailableCandidate,
                                      PolicyRepositoryContent uncommittedLookupUnavailableCandidate) {
        JdbcPolicyRepositoryStore baseStore = new JdbcPolicyRepositoryStore(database);
        UUID lostAcknowledgementId = UUID.randomUUID();
        RepositoryRevision afterAcknowledgementLoss = new JdbcPolicyRepositoryStore(
                faulting(database, Fault.LOSE_ACKNOWLEDGEMENT)).commit(codec.encode(lostAcknowledgementCandidate),
                codec.sha256(lostAcknowledgementCandidate), lostAcknowledgementId, "fault-test-actor", expectedHead);
        assertEquals(expectedHead + 1, afterAcknowledgementLoss.number());
        baseStore.confirmEligibility(lostAcknowledgementId, afterAcknowledgementLoss,
                baseStore.releaseOccurrence(lostAcknowledgementId, afterAcknowledgementLoss).occurrenceId());

        UUID preCommitId = UUID.randomUUID();
        JdbcPolicyRepositoryStore preCommitStore = new JdbcPolicyRepositoryStore(
                faulting(database, Fault.FAIL_REVISION_INSERT));
        assertThrows(PolicyRepositoryStoreException.class, () -> preCommitStore.commit(
                codec.encode(preCommitCandidate), codec.sha256(preCommitCandidate), preCommitId,
                "fault-test-actor", afterAcknowledgementLoss.number()));
        assertEquals(afterAcknowledgementLoss.number(), baseStore.current().orElseThrow().revision().number());
        assertFalse(operationExists(database, preCommitId));

        UUID committedButUnknownId = UUID.randomUUID();
        JdbcPolicyRepositoryStore committedButUnknownStore = new JdbcPolicyRepositoryStore(
                faulting(database, Fault.COMMIT_AND_WITHHOLD_LOOKUP));
        RepositoryCommitUncertainException committedUnknown = assertThrows(RepositoryCommitUncertainException.class,
                () -> committedButUnknownStore.commit(codec.encode(committedLookupUnavailableCandidate),
                        codec.sha256(committedLookupUnavailableCandidate), committedButUnknownId,
                        "fault-test-actor", afterAcknowledgementLoss.number()));
        assertEquals(committedButUnknownId, committedUnknown.operationId());
        StoredPolicyRevision committedRow = baseStore.latestCommitted().orElseThrow();
        assertEquals(afterAcknowledgementLoss.number() + 1, committedRow.revision().number());
        assertEquals(committedButUnknownId, committedRow.operationId());
        assertTrue(operationExists(database, committedButUnknownId));
        baseStore.confirmEligibility(committedButUnknownId, committedRow.revision(),
                baseStore.releaseOccurrence(committedButUnknownId, committedRow.revision()).occurrenceId());
        assertEquals(committedRow.revision(), baseStore.current().orElseThrow().revision());

        UUID uncommittedButUnknownId = UUID.randomUUID();
        JdbcPolicyRepositoryStore uncommittedButUnknownStore = new JdbcPolicyRepositoryStore(
                faulting(database, Fault.FAIL_INSERT_AND_WITHHOLD_LOOKUP));
        RepositoryCommitUncertainException uncommittedUnknown = assertThrows(RepositoryCommitUncertainException.class,
                () -> uncommittedButUnknownStore.commit(codec.encode(uncommittedLookupUnavailableCandidate),
                        codec.sha256(uncommittedLookupUnavailableCandidate), uncommittedButUnknownId,
                        "fault-test-actor", committedRow.revision().number()));
        assertEquals(uncommittedButUnknownId, uncommittedUnknown.operationId());
        assertEquals(committedRow.revision(), baseStore.current().orElseThrow().revision());
        assertFalse(operationExists(database, uncommittedButUnknownId));
        return baseStore.current().orElseThrow().revision();
    }

    private static boolean operationExists(DataSource database, UUID operationId) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT count(*) FROM themis_policy_revision WHERE operation_id = ?")) {
            statement.setObject(1, operationId);
            try (var rows = statement.executeQuery()) {
                return rows.next() && rows.getLong(1) == 1;
            }
        } catch (SQLException failure) {
            throw new IllegalStateException("base database operation lookup failed", failure);
        }
    }

    private static DataSource faulting(DataSource delegate, Fault fault) {
        AtomicBoolean commitAcknowledgementLost = new AtomicBoolean();
        AtomicBoolean revisionInsertFailed = new AtomicBoolean();
        AtomicBoolean lookupFailureUsed = new AtomicBoolean();
        return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(), new Class<?>[]{DataSource.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("getConnection")
                            && failReconciliationConnection(fault, commitAcknowledgementLost,
                            revisionInsertFailed, lookupFailureUsed)) {
                        throw new SQLException("fault fixture withheld reconciliation connection");
                    }
                    Object result = invoke(delegate, method, arguments);
                    if (result instanceof Connection connection) {
                        return connectionProxy(connection, fault, commitAcknowledgementLost, revisionInsertFailed);
                    }
                    return result;
                });
    }

    private static Connection connectionProxy(Connection delegate, Fault fault,
                                              AtomicBoolean commitAcknowledgementLost,
                                              AtomicBoolean revisionInsertFailed) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, method, arguments) -> {
                    if (method.getName().equals("prepareStatement") && arguments != null && arguments.length > 0
                            && arguments[0] instanceof String sql && sql.startsWith("INSERT INTO themis_policy_revision")) {
                        PreparedStatement statement = (PreparedStatement) invoke(delegate, method, arguments);
                        return insertProxy(statement, fault, revisionInsertFailed);
                    }
                    if (method.getName().equals("commit")) {
                        Object result = invoke(delegate, method, arguments);
                        if (fault == Fault.LOSE_ACKNOWLEDGEMENT || fault == Fault.COMMIT_AND_WITHHOLD_LOOKUP) {
                            commitAcknowledgementLost.set(true);
                            throw new SQLException("fault fixture lost acknowledgement after commit");
                        }
                        return result;
                    }
                    return invoke(delegate, method, arguments);
                });
    }

    private static PreparedStatement insertProxy(PreparedStatement delegate, Fault fault,
                                                 AtomicBoolean revisionInsertFailed) {
        return (PreparedStatement) Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class}, (proxy, method, arguments) -> {
                    if (method.getName().equals("executeUpdate")
                            && (fault == Fault.FAIL_REVISION_INSERT
                            || fault == Fault.FAIL_INSERT_AND_WITHHOLD_LOOKUP)) {
                        revisionInsertFailed.set(true);
                        throw new SQLException("fault fixture rejected revision insert before commit");
                    }
                    return invoke(delegate, method, arguments);
                });
    }

    private static boolean failReconciliationConnection(Fault fault, AtomicBoolean commitAcknowledgementLost,
                                                        AtomicBoolean revisionInsertFailed,
                                                        AtomicBoolean lookupFailureUsed) {
        boolean reconciliationReached = switch (fault) {
            case COMMIT_AND_WITHHOLD_LOOKUP -> commitAcknowledgementLost.get();
            case FAIL_INSERT_AND_WITHHOLD_LOOKUP -> revisionInsertFailed.get();
            default -> false;
        };
        return reconciliationReached && lookupFailureUsed.compareAndSet(false, true);
    }

    private static Object invoke(Object target, java.lang.reflect.Method method, Object[] arguments) throws Throwable {
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException failure) {
            throw failure.getCause();
        }
    }

    /** Identify the point at which the test interrupts the repository write or its acknowledgement. */
    private enum Fault {
        LOSE_ACKNOWLEDGEMENT,
        FAIL_REVISION_INSERT,
        COMMIT_AND_WITHHOLD_LOOKUP,
        FAIL_INSERT_AND_WITHHOLD_LOOKUP
    }
}