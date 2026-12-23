/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Clock;
import java.time.Duration;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/** Verify exact correspondence and transactional restrictions with a real writer and controlled authority. */
final class IntegrityReplayChecks {
    /** A denied last check must leave neither a cause nor a poisoned idempotency record. */
    static void verify(DataSource source, Clock clock) throws Exception {
        var database = new AuthoritativePostgres(source);
        new JdbcTargetRevisionStore(database, new TargetXmlCodec(), clock, Duration.ofSeconds(5)).initializeSchema();
        var store = new JdbcControlStateStore(database, clock);
        var initial = store.current();
        var origin = new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Themis"), UUID.randomUUID());
        var record = new ThemisIntegrityReport(UUID.randomUUID(), origin, "central-a", "scope-a",
                "THEMIS_REPOSITORY_INTEGRITY_FAILURE", UUID.randomUUID(), clock.instant(), clock.instant().plusSeconds(2));
        var parsed = ThemisIntegrityReport.decode(record.fields());
        assertEquals(record.fields(), parsed.fields());
        assertTrue(parsed.current(clock.instant(), Duration.ofMillis(20), Duration.ofSeconds(2)));
        assertFalse(parsed.current(record.expires().minusMillis(20), Duration.ofMillis(20), Duration.ofSeconds(2)));
        var actor = record.attribution("issuer|themis");
        assertEquals(actor, parsed.attribution("issuer|themis"));
        assertNotEquals(actor, parsed.attribution("issuer|someone-else"));
        var other = new java.util.HashMap<>(record.fields());
        other.put("deployment", "scope-b");
        assertNotEquals(actor, ThemisIntegrityReport.decode(other).attribution("issuer|themis"));
        other.put("action", "SYSTEM_HALT");
        assertThrows(IllegalArgumentException.class, () -> ThemisIntegrityReport.decode(other));
        var denied = store.recordThemisCause(record.occurrence(), record.reason(), actor, () -> false);
        assertEquals(ControlStateResult.Status.REJECTED, denied.status());
        assertEquals(initial, store.current());
        assertTrue(store.activeCauses().isEmpty());
        var applied = store.recordThemisCause(record.occurrence(), record.reason(), actor, () -> true);
        assertEquals(ControlState.HOLD_GLOBAL, applied.state());
        assertEquals(ControlStateResult.Status.REJECTED, store.recordThemisCause(record.occurrence(),
                record.reason(), parsed.attribution("other"), () -> true).status());
        var clear = store.clearAfterVerifiedRecovery(UUID.randomUUID(), applied.controlEpoch(), "recovery", () -> true);
        assertEquals(ControlState.NONE, clear.state());
        assertEquals(applied, store.recordThemisCause(record.occurrence(), record.reason(), actor, () -> true));
        assertEquals(clear.controlEpoch(), store.current().controlEpoch());
        assertTrue(store.activeCauses().isEmpty());
    }
}
