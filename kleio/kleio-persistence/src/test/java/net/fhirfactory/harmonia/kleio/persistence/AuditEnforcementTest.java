/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement.*;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Controlled decisions exercise the final guard with a real transactional database. */
class AuditEnforcementTest {
    private final Instant expiry = Instant.parse("2026-01-01T00:00:01Z");
    private final Instant now = expiry.minusSeconds(1);
    private final UUID reference = UUID.randomUUID();

    private Facts facts(Capability capability, Obligation obligation, boolean denied, boolean surviving) {
        return new Facts(reference, expiry, capability, Verdict.UNAVAILABLE, obligation,
                true, true, true, denied, surviving, false, false);
    }

    @Test void exceptionalAuthorityIsNarrowAndCannotImport() {
        for (var capability : Capability.values()) {
            for (var obligation : Obligation.values()) {
                var f = facts(capability, obligation, false, false);
                assertThrows(SecurityException.class, () -> AuditEnforcement.check(f, true, now));
                assertThrows(SecurityException.class, () -> AuditEnforcement.check(f, false, expiry));
                assertThrows(SecurityException.class, () -> AuditEnforcement.check(
                        facts(capability, obligation, true, false), false, now));
                assertThrows(SecurityException.class, () -> AuditEnforcement.check(
                        facts(capability, obligation, false, true), false, now));
                if (capability == Capability.FUNCTIONALLY_UNAVAILABLE && obligation != Obligation.OPTIONAL) {
                    assertEquals(Path.EXCEPTIONAL, AuditEnforcement.check(f, false, now));
                } else {
                    assertThrows(SecurityException.class, () -> AuditEnforcement.check(f, false, now));
                }
            }
        }
    }

    /** A late pool response must release its connection without ever starting a transaction. */
    @Test @Timeout(90)
    void latePoolResponseCannotStartPersistence() throws Exception {
        try {
            start();
            var unblock = new java.util.concurrent.CountDownLatch(1);
            var closed = new java.util.concurrent.CountDownLatch(1);
            var source = (javax.sql.DataSource) java.lang.reflect.Proxy.newProxyInstance(
                    getClass().getClassLoader(), new Class<?>[]{javax.sql.DataSource.class}, (proxy, method, args) -> {
                        if (!method.getName().equals("getConnection")) {
                            return method.invoke(dataSource, args);
                        }
                        if (!unblock.await(5, java.util.concurrent.TimeUnit.SECONDS)) {
                            throw new java.sql.SQLException();
                        }
                        var delegate = dataSource.getConnection();
                        return java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
                                new Class<?>[]{java.sql.Connection.class}, (connection, action, params) -> {
                                    Object result = action.invoke(delegate, params);
                                    if (action.getName().equals("close")) {
                                        closed.countDown();
                                    }
                                    return result;
                                });
                    });
            UUID id = UUID.randomUUID();
            var parcel = parcel(id, PAYLOAD, Map.of());
            try {
                assertFalse(store(source).establish(parcel, DETECTOR).confirms(parcel));
            } finally {
                unblock.countDown();
            }
            assertTrue(closed.await(4, java.util.concurrent.TimeUnit.SECONDS));
            assertEquals(0, rowCount("kleio.audit_context", id));
            assertEquals(0, rowCount("kleio.audit_value", id));
        } finally {
            stop();
        }
    }

    /** A blocked table must consume only the lock allowance. Releasing it permits an exact retry. */
    @Test @Timeout(90)
    void lockContentionCannotCommitAfterRefusal() throws Exception {
        try {
            start();
            var writer = store(dataSource);
            var id = UUID.randomUUID();
            var source = parcel(id, PAYLOAD, Map.of(10, DETECTOR));
            try (var c = administratorDataSource.getConnection(); var stmt = c.createStatement()) {
                c.setAutoCommit(false);
                stmt.execute("LOCK TABLE kleio.audit_context IN ACCESS EXCLUSIVE MODE");
                assertFalse(writer.establish(source, DETECTOR).confirms(source));
                c.rollback();
            }
            assertEquals(0, rowCount("kleio.audit_context", id));
            assertTrue(writer.establish(source, DETECTOR).confirms(source));
        } finally {
            stop();
        }
    }

    @Test @Timeout(90)
    void expiryRollsBackOriginalEvidenceSurvivesRecoveryAndReplay() throws Exception {
        try {
            start();
            var id = UUID.randomUUID();
            var member = UUID.randomUUID();
            var dispatch = UUID.randomUUID();
            var op = new AuditOperation(UUID.randomUUID(), "test", "synthetic", null, null, null, null, null, null);
            var source = parcel(id, PAYLOAD, Map.of(10, DETECTOR));
            var calls = new AtomicInteger();
            var central = new AuditCentral(store(dataSource), new AuditCentral.Authority() {
                /** Apply the controlled sender checks before the writer sees this occurrence. */
                public AuditCentral.Admission admit(UUID peer, AuditParcel assertion) {
                    int call = calls.incrementAndGet();
                    var current = call > 4 ? new Facts(UUID.randomUUID(), expiry, Capability.AVAILABLE, Verdict.PERMIT,
                            Obligation.ARCHITECTURAL, true, true, true, false, true, false, false)
                            : facts(Capability.FUNCTIONALLY_UNAVAILABLE, Obligation.ARCHITECTURAL, false, false);
                    return AuditCentral.Admission.verified(DETECTOR, op, dispatch, current, false, call == 2 ? expiry : now);
                }
                /** Apply the fixture response gate after the authority has finished processing. */
                public boolean confirm(UUID peer, AuditCentral.Admission admission, AuditParcel established) {
                    return peer.equals(member);
                }
            });
            assertFalse(central.establish(member, op.binding(), source).confirms(source));
            assertEquals(0, rowCount("kleio.audit_context", id));
            assertEquals(0, rowCount("kleio.audit_value", id));
            var result = central.establish(member, op.binding(), source);
            assertTrue(result.confirms(source));
            assertEquals(result, central.establish(member, op.binding(), source));
            try (var connection = administratorDataSource.getConnection();
                 var stmt = connection.prepareStatement("SELECT enforcement_refs FROM kleio.audit_context WHERE event_id=?")) {
                stmt.setObject(1, id);
                try (var rows = stmt.executeQuery()) {
                    assertTrue(rows.next());
                    assertArrayEquals(new String[]{dispatch.toString(), reference.toString(), "EXCEPTIONAL"},
                            (String[]) rows.getArray(1).getArray());
                    assertFalse(rows.next());
                }
            }
        } finally {
            stop();
        }
    }
}
