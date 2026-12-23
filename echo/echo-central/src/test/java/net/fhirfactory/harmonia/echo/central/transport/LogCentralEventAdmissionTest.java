/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.transport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.provenance.LogEventSourceAttestation;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.testing.TestSatelliteAttestations;
import net.fhirfactory.harmonia.echo.central.persistence.FixtureRecoveryWitness;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.persistence.LossEvidence;
import net.fhirfactory.harmonia.echo.central.persistence.LossEvidenceVerifier;
import net.fhirfactory.harmonia.echo.central.persistence.LossReport;
import net.fhirfactory.harmonia.echo.central.persistence.PersistenceAttempt;
import net.fhirfactory.harmonia.echo.central.persistence.PersistenceAttemptListener;
import net.fhirfactory.harmonia.echo.central.security.ThemisOperationGate;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/** Proves Central checks verified signer origin, domain policy and bounded storage before allowing an application ACK. */
class LogCentralEventAdmissionTest {
    private static final UUID CENTRAL_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
    private static final UUID SATELLITE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");
    private final AtomicReference<DecisionOutcome> policy = new AtomicReference<>(DecisionOutcome.PERMIT);
    private final AtomicInteger policyCalls = new AtomicInteger();
    private LogCentralPersistenceService persistence;
    private BlockingPersistenceDataSource dataSource;

    @AfterEach
    void tearDown() {
        if (persistence != null) {
            if (dataSource != null) {
                dataSource.allowCommit.countDown();
            }
            persistence.close();
        }
    }

    @Test
    void wrongDomainAndForeignOriginAreRejectedBeforeThemisOrStorage() {
        LogCentralEventAdmission admission = admission(1);
        LogEvent error = event(LogSeverity.ERROR, SATELLITE_ID);

        assertFalse(admission.admit(DeliveryDomain.ASYNCHRONOUS, error,
                TestSatelliteAttestations.sign(error)));
        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS, error,
                new LogEventSourceAttestation(UUID.randomUUID(), DeliveryDomain.SYNCHRONOUS, new byte[64])));
        assertEquals(0, policyCalls.get());
        assertEquals(0, persistence.pendingCount());
    }

    @Test
    void implausiblyTimedEventIsRejectedBeforeThemisOrStorage() {
        LogCentralEventAdmission admission = admission(1);
        LogEvent future = new LogEventFactory(SATELLITE_ID,
                Clock.fixed(Instant.now().plus(Duration.ofDays(2)), ZoneOffset.UTC)).create(LogSeverity.ERROR,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS, future, TestSatelliteAttestations.sign(future)));
        assertEquals(0, policyCalls.get());
        assertEquals(0, persistence.pendingCount());
    }

    @Test
    void subMicrosecondEventTimeIsRejectedBeforeThemisOrStorage() {
        LogCentralEventAdmission admission = admission(1);
        LogEvent nonRepresentable = LogEventFactory.restoreTrusted(UUID.fromString(
                        "c2b8e1f4-37a9-4d5e-8f60-71a2b3c4d5e6"), SATELLITE_ID, NOW.plusNanos(1),
                LogSeverity.ERROR, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                LogClassification.APPLICATION_EVENT);

        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS, nonRepresentable,
                TestSatelliteAttestations.sign(nonRepresentable)));
        assertEquals(0, policyCalls.get());
        assertEquals(0, persistence.pendingCount());
    }

    @Test
    void contextualIdentifierMarkerIsRejectedBeforeThemisOrStorage() {
        LogCentralEventAdmission admission = admission(1);
        LogEvent unsafe = LogEventFactory.restoreTrusted(UUID.fromString(
                        "00000000-0000-4000-8000-009876543210"), SATELLITE_ID, NOW, LogSeverity.ERROR,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);

        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS, unsafe, TestSatelliteAttestations.sign(unsafe)));
        assertEquals(0, policyCalls.get());
        assertEquals(0, persistence.pendingCount());
    }

    @Test
    void onlyThemisPermittedEventsWithAvailableCapacityBecomeAccepted() throws Exception {
        LogCentralEventAdmission admission = admission(1);
        LogEvent first = event(LogSeverity.ERROR, SATELLITE_ID);

        assertTrue(admission.admit(DeliveryDomain.SYNCHRONOUS, first, TestSatelliteAttestations.sign(first)));
        assertTrue(dataSource.commitEntered.await(2, TimeUnit.SECONDS));
        assertEquals(1, policyCalls.get());
        LogEvent second = event(LogSeverity.WARN, SATELLITE_ID);
        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS, second,
                TestSatelliteAttestations.sign(second)));

        policy.set(DecisionOutcome.DENY);
        LogEvent foreign = event(LogSeverity.ERROR, UUID.randomUUID());
        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS, foreign, TestSatelliteAttestations.sign(foreign)));
        LogEvent denied = event(LogSeverity.ERROR, SATELLITE_ID);
        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS, denied, TestSatelliteAttestations.sign(denied)));
        assertEquals(0L, persistence.statistics().outcomes().get(DeliveryOutcome.CONFIRMED_LOSS));
    }

    @Test
    void acceptedCentralAdmissionWithQualifiedLossUsesSafeAlternateWhenPrimaryFails() throws Exception {
        LogEvent event = event(LogSeverity.ERROR, SATELLITE_ID);
        UUID evidenceId = UUID.randomUUID();
        FixtureRecoveryWitness witness = new FixtureRecoveryWitness(new FixtureRecoveryWitness.Facts(event.eventId(),
                event.originatingNodeId(), evidenceId, NOW, NOW, true, true, true,
                false, false, false, false, 1));
        PersistenceAttemptListener primary = new PersistenceAttemptListener() {
            @Override
            public void onAttempt(PersistenceAttempt attempt) {
            }

            @Override
            public boolean onLossReport(LossReport report) {
                throw new IllegalStateException("SYNTHETIC_MRN_MARKER");
            }
        };
        LogCentralEventAdmission admission = admission(1, witness, primary);
        dataSource.failNextBatch.set(true);
        ByteArrayOutputStream console = new ByteArrayOutputStream();
        PrintStream originalError = System.err;
        System.setErr(new PrintStream(console, true, java.nio.charset.StandardCharsets.UTF_8));

        try {
            assertTrue(admission.admit(DeliveryDomain.SYNCHRONOUS, event, TestSatelliteAttestations.sign(event)));
            awaitRollback(event.eventId());
            assertTrue(persistence.confirmPermanentLoss(new LossEvidence(event.eventId(), evidenceId, NOW)));

            assertEquals(1, policyCalls.get());
            assertEquals(1L, persistence.statistics().outcomes().get(DeliveryOutcome.CONFIRMED_LOSS));
            assertEquals(event.originatingNodeId(), persistence.lossReports().getFirst().originatingNodeId());
            assertTrue(console.toString(java.nio.charset.StandardCharsets.UTF_8).contains(
                    "HARMONIA_ECHO_CONFIRMED_LOSS"));
            assertTrue(console.toString(java.nio.charset.StandardCharsets.UTF_8).contains(event.eventId().toString()));
            assertFalse(console.toString(java.nio.charset.StandardCharsets.UTF_8).contains("SYNTHETIC_MRN_MARKER"));
        } finally {
            System.setErr(originalError);
        }
    }

    private LogCentralEventAdmission admission(int capacity) {
        return admission(capacity, (evidence, state) -> Optional.empty(), attempt -> { });
    }

    private LogCentralEventAdmission admission(int capacity, LossEvidenceVerifier lossVerifier,
                                               PersistenceAttemptListener attemptListener) {
        dataSource = new BlockingPersistenceDataSource();
        persistence = new LogCentralPersistenceService(dataSource, capacity, 1, 1,
                Duration.ofSeconds(1), Clock.fixed(NOW, ZoneOffset.UTC), attemptListener, lossVerifier);
        persistence.start();
        ThemisOperationGate gate = new ThemisOperationGate(authoriser(), operations(),
                Clock.fixed(NOW, ZoneOffset.UTC));
        return new LogCentralEventAdmission(persistence, gate, servicePassport(),
                TestSatelliteAttestations.verifier(SATELLITE_ID));
    }

    private LocalAuthoriser authoriser() {
        return (passport, request) -> {
            policyCalls.incrementAndGet();
            DecisionOutcome outcome = policy.get();
            RepositoryRevision revision = new RepositoryRevision(4, "a".repeat(64));
            ReasonCode reason = outcome == DecisionOutcome.PERMIT
                    ? ReasonCode.PERMITTED : ReasonCode.NO_COMPLETE_GRANT;
            AuthorisationDecision item = new AuthorisationDecision(outcome, reason, revision,
                    "role.themis-satellite-agent", NOW);
            return new GroupedAuthorisationDecision(request.requestId(), outcome, reason, List.of(item), revision,
                    "role.themis-satellite-agent", NOW);
        };
    }

    private static InfrastructureOperationCatalogue operations() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        AuthorisationDictionaryGenerator generator = new AuthorisationDictionaryGenerator(json,
                new PolicyRepositoryCodec(json), new PolicyValidator());
        return new InfrastructureOperationCatalogue(generator);
    }

    private static SignedPassport servicePassport() {
        Passport claims = new Passport(UUID.randomUUID(), "synthetic-central-service",
                "role.themis-satellite-agent", NOW.minusSeconds(1), NOW.plusSeconds(60), 1);
        return new SignedPassport(claims, "test-key", new byte[]{1, 2, 3}, new byte[]{4, 5, 6});
    }

    private static LogEvent event(LogSeverity severity, UUID origin) {
        return new LogEventFactory(origin, Clock.fixed(NOW, ZoneOffset.UTC)).create(severity,
                LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT, LogClassification.APPLICATION_EVENT);
    }

    private void awaitRollback(UUID eventId) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (System.nanoTime() < deadline) {
            var status = persistence.status(eventId);
            if (status.isPresent() && !status.get().writing()
                    && status.get().latestOutcome() == DeliveryOutcome.ROLLED_BACK) {
                return;
            }
            Thread.sleep(2);
        }
        throw new AssertionError("accepted Central event did not reach the controlled rollback witness");
    }

    private static final class BlockingPersistenceDataSource implements DataSource {
        private final CountDownLatch commitEntered = new CountDownLatch(1);
        private final CountDownLatch allowCommit = new CountDownLatch(1);
        private final AtomicBoolean failNextBatch = new AtomicBoolean();

        @Override
        public Connection getConnection() {
            PreparedStatement statement = proxy(PreparedStatement.class, (proxy, method, arguments) -> switch (
                    method.getName()) {
                case "setObject", "setTimestamp", "setString", "setBytes", "setInt", "close" -> null;
                case "addBatch" -> null;
                case "executeBatch" -> new int[]{failNextBatch.getAndSet(false)
                        ? Statement.EXECUTE_FAILED : 1};
                default -> defaultValue(method.getReturnType());
            });
            return proxy(Connection.class, (proxy, method, arguments) -> switch (method.getName()) {
                case "setAutoCommit", "close", "rollback" -> null;
                case "prepareStatement" -> statement;
                case "commit" -> {
                    commitEntered.countDown();
                    allowCommit.await(5, TimeUnit.SECONDS);
                    yield null;
                }
                case "isClosed" -> false;
                case "getAutoCommit" -> false;
                case "isWrapperFor" -> false;
                case "unwrap" -> throw new SQLException("not a wrapper");
                default -> defaultValue(method.getReturnType());
            });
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
            throw new SQLException("not a wrapper");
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
            if (type == float.class) {
                return 0.0f;
            }
            if (type == double.class) {
                return 0.0d;
            }
            if (type == byte.class) {
                return (byte) 0;
            }
            if (type == short.class) {
                return (short) 0;
            }
            if (type == char.class) {
                return '\0';
            }
            return null;
        }
    }
}