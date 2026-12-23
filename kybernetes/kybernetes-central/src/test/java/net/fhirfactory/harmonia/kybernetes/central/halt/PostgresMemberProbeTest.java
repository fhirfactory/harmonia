/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Distinguishes confirmed PostgreSQL member communication loss from shared observer failures. */
class PostgresMemberProbeTest {
    private static final Instant NOW = Instant.parse("2026-12-16T00:00:00Z");
    private static final Set<String> MEMBERS = Set.of("pg-primary", "pg-standby");

    @Test
    @DisplayName("KYBERNETES-HALT-0002 common-mode credential failures cannot confirm pair loss")
    void sharedCredentialFailureIsNotMemberUnavailability() {
        List<DatabaseMemberEvidence> samples = new ArrayList<>();
        for (String observer : Set.of("central-a", "central-b")) {
            for (String member : MEMBERS) {
                samples.add(probe(observer, member, "28P01"));
            }
        }

        assertTrue(samples.stream().noneMatch(DatabaseMemberEvidence::qualifiedUnavailable));
        assertEquals(PairLossCondition.INSUFFICIENT, new PairLossQualifier()
                .qualify(MEMBERS, "prod", samples, NOW, Duration.ofSeconds(5)).condition());
    }

    @Test
    @DisplayName("KYBERNETES-HALT-0002 connection-class failure qualifies that member as unreachable")
    void communicationFailureCanEstablishMemberUnavailability() {
        DatabaseMemberEvidence result = probe("central-a", "pg-primary", "08006");

        assertFalse(result.reachable());
        assertTrue(result.qualifiedUnavailable());
    }

    private static DatabaseMemberEvidence probe(String observer, String member, String sqlState) {
        DataSource source = (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
                new Class<?>[]{DataSource.class}, (proxy, method, arguments) -> {
                    if (method.getName().equals("getConnection")) {
                        throw new java.sql.SQLException("probe unavailable", sqlState);
                    }
                    throw new UnsupportedOperationException("unexpected DataSource method");
                });
        return new PostgresMemberProbe("prod", member, observer, source, Duration.ofSeconds(5),
                Clock.fixed(NOW, ZoneOffset.UTC)).probe();
    }
}