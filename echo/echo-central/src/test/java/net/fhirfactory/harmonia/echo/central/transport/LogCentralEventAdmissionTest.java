/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.transport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryOutcome;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import net.fhirfactory.harmonia.echo.central.persistence.LogCentralPersistenceService;
import net.fhirfactory.harmonia.echo.central.persistence.LossEvidence;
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
import org.postgresql.ds.PGSimpleDataSource;

/** Proves Central checks actual member origin, domain policy and bounded storage before allowing a transport ACK. */
class LogCentralEventAdmissionTest {
    private static final UUID CENTRAL_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174002");
    private static final UUID SATELLITE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174001");
    private static final UUID LOSS_EVIDENCE_ID = UUID.fromString("123e4567-e89b-42d3-a456-426614174099");
    private static final Instant NOW = Instant.parse("2026-12-09T20:08:00Z");
    private final AtomicReference<DecisionOutcome> policy = new AtomicReference<>(DecisionOutcome.PERMIT);
    private final AtomicInteger policyCalls = new AtomicInteger();
    private LogCentralPersistenceService persistence;
    private LogEvent pendingEvent;

    @AfterEach
    void tearDown() throws Exception {
        if (persistence != null) {
            if (pendingEvent != null && persistence.status(pendingEvent.eventId()).isPresent()) {
                awaitNotWriting(pendingEvent.eventId());
                assertTrue(persistence.confirmPermanentLoss(new LossEvidence(pendingEvent.eventId(),
                        LOSS_EVIDENCE_ID, NOW)));
            }
            persistence.close();
        }
    }

    @Test
    void wrongDomainAndForeignOriginAreRejectedBeforeThemisOrStorage() {
        LogCentralEventAdmission admission = admission(1);
        LogEvent error = event(LogSeverity.ERROR, SATELLITE_ID);

        assertFalse(admission.admit(DeliveryDomain.ASYNCHRONOUS, error, SATELLITE_ID));
        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS, error, UUID.randomUUID()));
        assertEquals(0, policyCalls.get());
        assertEquals(0, persistence.pendingCount());
    }

    @Test
    void onlyThemisPermittedEventsWithAvailableCapacityBecomeAccepted() throws Exception {
        LogCentralEventAdmission admission = admission(1);
        LogEvent first = event(LogSeverity.ERROR, SATELLITE_ID);
        pendingEvent = first;

        assertTrue(admission.admit(DeliveryDomain.SYNCHRONOUS, first, SATELLITE_ID));
        assertEquals(1, policyCalls.get());
        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS,
                event(LogSeverity.WARN, SATELLITE_ID), SATELLITE_ID));

        policy.set(DecisionOutcome.DENY);
        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS,
                event(LogSeverity.ERROR, UUID.randomUUID()), UUID.randomUUID()));
        assertFalse(admission.admit(DeliveryDomain.SYNCHRONOUS,
                event(LogSeverity.ERROR, SATELLITE_ID), SATELLITE_ID));
        assertEquals(0L, persistence.statistics().outcomes().get(DeliveryOutcome.CONFIRMED_LOSS));
    }

    private LogCentralEventAdmission admission(int capacity) {
        PGSimpleDataSource unreachable = new PGSimpleDataSource();
        unreachable.setURL("jdbc:postgresql://127.0.0.1:1/echo?connectTimeout=1&sslmode=disable");
        unreachable.setUser("echo-unavailable-test");
        unreachable.setPassword("test-only-unavailable");
        persistence = new LogCentralPersistenceService(unreachable, capacity, 1, 1,
                Duration.ofSeconds(1), Clock.fixed(NOW, ZoneOffset.UTC), attempt -> { }, evidence -> true);
        persistence.start();
        ThemisOperationGate gate = new ThemisOperationGate(authoriser(), operations(),
                Clock.fixed(NOW, ZoneOffset.UTC));
        return new LogCentralEventAdmission(persistence, gate, servicePassport());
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

    private void awaitNotWriting(UUID eventId) throws Exception {
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            var status = persistence.status(eventId);
            if (status.isPresent() && !status.get().writing()) {
                return;
            }
            Thread.sleep(2);
        }
        throw new AssertionError("Central persistence event did not reach a recoverable wait state");
    }
}