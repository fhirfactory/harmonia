/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.PrintWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.Set;
import java.util.logging.Logger;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.privacy.PermittedLogEventValidator;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import org.junit.jupiter.api.Test;

/** Proves raw persisted candidates are independently validated before trusted typed restoration. */
class LogEventQueryServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-10T12:00:00Z");
    private static final UUID ORIGIN = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope SCOPE =
            new net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope(Set.of(ORIGIN),
                    NOW.minusSeconds(10), NOW.plusSeconds(10));

    @Test
    void permittedPersistedCandidateRestoresOnlyAfterRawValidation() {
        LogEventCandidateDisclosureValidator.Candidate candidate = candidate("INFO", NOW);

        RetrievedLogEvent retrieved = service(candidate).query(query(), SCOPE).getFirst();
        LogEvent event = retrieved.event();

        assertEquals(candidate.eventId(), event.eventId());
        assertEquals(candidate.originatingNodeId(), event.originatingNodeId());
        assertFalse(event.sourceCreated());
        assertEquals(SourceProvenanceStatus.VERIFIED, retrieved.sourceProvenance());
    }

    @Test
    void contaminatedEnumIsAResponseValidationFailureNotAStoreFailure() {
        LogEventCandidateDisclosureValidator.Candidate candidate = candidate("SYNTHETIC_MRN_MARKER", NOW);

        LogEventDisclosureException failure = assertThrows(LogEventDisclosureException.class,
                () -> service(candidate).query(query(), SCOPE));

        assertFalse(failure.getMessage().contains("SYNTHETIC_MRN_MARKER"));
    }

    @Test
    void repeatedCandidateIdentityIsRejectedBeforeRestoration() {
        UUID eventId = ORIGIN;
        LogEventCandidateDisclosureValidator.Candidate candidate = new LogEventCandidateDisclosureValidator.Candidate(
                eventId, ORIGIN, NOW, "INFO", "APPLICATION", "APPLICATION_EVENT", "APPLICATION_EVENT");

        assertThrows(LogEventDisclosureException.class, () -> service(candidate).query(query(), SCOPE));
    }

    @Test
    void implausibleCandidateTimeIsRejectedBeforeRestoration() {
        LogEventCandidateDisclosureValidator.Candidate candidate = candidate("INFO", NOW.plus(Duration.ofHours(1)));

        assertThrows(LogEventDisclosureException.class, () -> service(candidate).query(query(), SCOPE));
    }

    @Test
    void staleCandidateTimeIsRejectedBeforeRestoration() {
        LogEventCandidateDisclosureValidator.Candidate candidate = candidate("INFO", NOW.minus(Duration.ofDays(367)));

        assertThrows(LogEventDisclosureException.class, () -> service(candidate).query(query(), SCOPE));
    }

    @Test
    void missingRawEnumIsAResponseValidationFailure() {
        LogEventCandidateDisclosureValidator.Candidate candidate = candidate(null, NOW);

        assertThrows(LogEventDisclosureException.class, () -> service(candidate).query(query(), SCOPE));
    }

    @Test
    void everyPersistedEnumColumnIsIndependentlyAllowlisted() {
        LogEventCandidateDisclosureValidator.Candidate badComponent = new LogEventCandidateDisclosureValidator.Candidate(
                UUID.randomUUID(), ORIGIN, NOW, "INFO", "SYNTHETIC_MRN_MARKER", "APPLICATION_EVENT",
                "APPLICATION_EVENT");
        LogEventCandidateDisclosureValidator.Candidate badOperation = new LogEventCandidateDisclosureValidator.Candidate(
                UUID.randomUUID(), ORIGIN, NOW, "INFO", "APPLICATION", "SYNTHETIC_MRN_MARKER",
                "APPLICATION_EVENT");
        LogEventCandidateDisclosureValidator.Candidate badClassification =
                new LogEventCandidateDisclosureValidator.Candidate(UUID.randomUUID(), ORIGIN, NOW, "INFO",
                        "APPLICATION", "APPLICATION_EVENT", "SYNTHETIC_MRN_MARKER");

        assertThrows(LogEventDisclosureException.class, () -> service(badComponent).query(query(), SCOPE));
        assertThrows(LogEventDisclosureException.class, () -> service(badOperation).query(query(), SCOPE));
        assertThrows(LogEventDisclosureException.class, () -> service(badClassification).query(query(), SCOPE));
    }

    @Test
    void nonV4RawIdentityIsRejectedBeforeRestoration() {
        UUID nonV4 = UUID.fromString("123e4567-e89b-12d3-a456-426614174099");
        LogEventCandidateDisclosureValidator.Candidate candidate = new LogEventCandidateDisclosureValidator.Candidate(
                UUID.randomUUID(), nonV4, NOW, "INFO", "APPLICATION", "APPLICATION_EVENT", "APPLICATION_EVENT");

        assertThrows(LogEventDisclosureException.class, () -> service(candidate).query(query(), SCOPE));
    }

    @Test
    void postQueryScopeCheckRejectsOutOfScopePersistedCandidate() {
        LogEventCandidateDisclosureValidator.Candidate candidate = candidate("INFO", NOW);
        var scope = new net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope(
                Set.of(UUID.fromString("223e4567-e89b-42d3-a456-426614174000")),
                NOW.minusSeconds(1), NOW.plusSeconds(1));

        assertThrows(LogEventDisclosureException.class, () -> service(candidate).query(query(), scope));
    }

    @Test
    void authorizedEffectiveRangeBeyondConfiguredMaximumIsClassifiedAsTooBroad() {
        var broadScope = new net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope(Set.of(ORIGIN),
                NOW.minus(Duration.ofMinutes(5)), NOW.plus(Duration.ofMinutes(5)));
        LogEventQuery broadQuery = new LogEventQuery(Set.of(ORIGIN), NOW.minus(Duration.ofMinutes(2)),
                NOW.plus(Duration.ofMinutes(2)));
        LogEventQueryService boundedService = new LogEventQueryService(
                dataSource(candidate("INFO", NOW)), 10, Duration.ofMinutes(1),
                new LogEventCandidateDisclosureValidator(Clock.fixed(NOW, ZoneOffset.UTC)),
                new PermittedLogEventValidator(Clock.fixed(NOW, ZoneOffset.UTC)),
                TestSatelliteAttestations.verifier(ORIGIN));

        assertThrows(LogEventQueryTooBroadException.class, () -> boundedService.query(broadQuery, broadScope));
    }

    @Test
    void typedDisclosureBoundaryRejectsCandidateIndependentlyOfRawRowValidation() {
        LogEventCandidateDisclosureValidator.Candidate candidate = candidate("INFO", NOW);
        LogEventQueryService service = new LogEventQueryService(dataSource(candidate), 10, Duration.ofDays(1),
                new LogEventCandidateDisclosureValidator(Clock.fixed(NOW, ZoneOffset.UTC)),
                event -> net.fhirfactory.harmonia.echo.api.privacy.PrivacyValidation.rejected(),
                TestSatelliteAttestations.verifier(ORIGIN));

        assertThrows(LogEventDisclosureException.class, () -> service.query(query(), SCOPE));
    }

    private static LogEventQueryService service(LogEventCandidateDisclosureValidator.Candidate candidate) {
        return new LogEventQueryService(dataSource(candidate), 10, Duration.ofDays(1),
                new LogEventCandidateDisclosureValidator(Clock.fixed(NOW, ZoneOffset.UTC)),
                new PermittedLogEventValidator(Clock.fixed(NOW, ZoneOffset.UTC)),
                TestSatelliteAttestations.verifier(ORIGIN));
    }

    private static LogEventQuery query() {
        return new LogEventQuery(Set.of(ORIGIN), NOW.minusSeconds(1), NOW.plusSeconds(1));
    }

    private static LogEventCandidateDisclosureValidator.Candidate candidate(String severity, Instant occurredAt) {
        UUID eventId;
        do {
            eventId = UUID.randomUUID();
        } while (eventId.equals(ORIGIN));
        return new LogEventCandidateDisclosureValidator.Candidate(eventId, ORIGIN, occurredAt, severity,
                "APPLICATION", "APPLICATION_EVENT", "APPLICATION_EVENT");
    }

    private static DataSource dataSource(LogEventCandidateDisclosureValidator.Candidate candidate) {
        ResultSet rows = proxy(ResultSet.class, (proxy, method, arguments) -> switch (method.getName()) {
            case "getLong" -> 1L;
            case "getInt" -> 3;
            case "wasNull" -> false;
            case "getObject" -> switch ((Integer) arguments[0]) {
                case 2 -> candidate.eventId();
                case 3 -> candidate.originatingNodeId();
                case 4 -> candidate.occurredAt() == null ? null
                        : OffsetDateTime.ofInstant(candidate.occurredAt(), ZoneOffset.UTC);
                case 9 -> null;
                default -> throw new SQLException("unsupported fixture column");
            };
            case "getString" -> switch ((Integer) arguments[0]) {
                case 5 -> candidate.severity();
                case 6 -> candidate.component();
                case 7 -> candidate.operation();
                case 8 -> candidate.classification();
                case 12 -> "SIGNED";
                default -> throw new SQLException("unsupported fixture column");
            };
            case "getBytes" -> sourceSignature(candidate);
            case "close" -> null;
            default -> throw new UnsupportedOperationException(method.getName());
        });
        PreparedStatement statement = proxy(PreparedStatement.class, (proxy, method, arguments) -> switch (method.getName()) {
            case "executeQuery" -> rows;
            case "setArray", "setObject", "setTimestamp", "setInt", "close" -> null;
            default -> throw new UnsupportedOperationException(method.getName());
        });
        PreparedStatement epochs = proxy(PreparedStatement.class, (proxy, method, arguments) -> switch (method.getName()) {
            case "executeQuery" -> epochLedgerRows();
            case "close" -> null;
            default -> throw new UnsupportedOperationException(method.getName());
        });
        PreparedStatement cutovers = proxy(PreparedStatement.class, (proxy, method, arguments) -> switch (method.getName()) {
            case "executeQuery" -> initialCutoverRows();
            case "close" -> null;
            default -> throw new UnsupportedOperationException(method.getName());
        });
        Connection connection = proxy(Connection.class, (proxy, method, arguments) -> switch (method.getName()) {
            case "setReadOnly", "setAutoCommit", "setTransactionIsolation", "rollback", "close" -> null;
            case "prepareStatement" -> {
                String sql = (String) arguments[0];
                if (sql.contains("provenance_cutover")) {
                    yield cutovers;
                }
                yield sql.contains("provenance_epoch") ? epochs : statement;
            }
            case "createArrayOf" -> proxy(java.sql.Array.class, (array, arrayMethod, arrayArguments) ->
                    arrayMethod.getName().equals("free") ? null : throwUnsupported(arrayMethod.getName()));
            default -> throw new UnsupportedOperationException(method.getName());
        });
        return new DataSource() {
            @Override
            public Connection getConnection() {
                return connection;
            }

            @Override
            public Connection getConnection(String username, String password) {
                return connection;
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
        };
    }

    private static byte[] sourceSignature(LogEventCandidateDisclosureValidator.Candidate candidate) {
        try {
            LogEvent event = LogEventFactory.restoreTrusted(candidate.eventId(), candidate.originatingNodeId(),
                    candidate.occurredAt(), net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity.valueOf(
                            candidate.severity()), net.fhirfactory.harmonia.echo.api.valuesets.LogComponent.valueOf(
                            candidate.component()), net.fhirfactory.harmonia.echo.api.valuesets.LogOperation.valueOf(
                            candidate.operation()), net.fhirfactory.harmonia.echo.api.valuesets.LogClassification.valueOf(
                            candidate.classification()));
            return TestSatelliteAttestations.sign(event).signature();
        } catch (RuntimeException unsafeCandidate) {
            return new byte[64];
        }
    }

    /** Supplies an empty INITIAL epoch ending at sequence one for the signed-only Retrieval fixture. */
    private static ResultSet epochLedgerRows() {
        return proxy(ResultSet.class, (proxy, method, arguments) -> switch (method.getName()) {
            case "getLong" -> switch ((Integer) arguments[0]) {
                case 1 -> 1L;
                case 2 -> 2L;
                case 3 -> 1L;
                case 4 -> 0L;
                default -> throw new SQLException("unsupported epoch fixture column");
            };
            case "getBytes" -> new byte[32];
            case "wasNull" -> false;
            case "close" -> null;
            default -> throw new UnsupportedOperationException(method.getName());
        });
    }

    /** Supplies the single INITIAL establishment corresponding to the fixture epoch. */
    private static ResultSet initialCutoverRows() {
        return proxy(ResultSet.class, (proxy, method, arguments) -> switch (method.getName()) {
            case "getLong" -> switch ((Integer) arguments[0]) {
                case 1, 4 -> 1L;
                case 3 -> 1L;
                default -> throw new SQLException("unsupported cutover fixture column");
            };
            case "getString" -> "INITIAL";
            case "wasNull" -> false;
            case "close" -> null;
            default -> throw new UnsupportedOperationException(method.getName());
        });
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        java.util.concurrent.atomic.AtomicInteger rowIndex = new java.util.concurrent.atomic.AtomicInteger(-1);
        InvocationHandler withFixtureState = (instance, method, arguments) -> {
            if (type == ResultSet.class && method.getName().equals("next")) {
                return rowIndex.incrementAndGet() == 0;
            }
            return handler.invoke(instance, method, arguments);
        };
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, withFixtureState));
    }

    private static Object throwUnsupported(String method) {
        throw new UnsupportedOperationException(method);
    }
}
