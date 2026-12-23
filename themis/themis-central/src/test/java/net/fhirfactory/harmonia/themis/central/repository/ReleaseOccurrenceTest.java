/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Verify durable repository-side correlation independently of the live Kleio acknowledgement gate. */
class ReleaseOccurrenceTest {
    @Test
    @Timeout(90)
    void competingStoresRecoverOnePendingObservationAndRequireItsExactAcknowledgement() throws Exception {
        try (var db = new PostgreSQLContainer("postgres:16-alpine")) {
            db.start();
            var source = new PGSimpleDataSource();
            source.setURL(db.getJdbcUrl());
            source.setUser(db.getUsername());
            source.setPassword(db.getPassword());
            source.setConnectTimeout(5);
            source.setSocketTimeout(10);
            var first = new JdbcPolicyRepositoryStore(source);
            first.initialize();
            var other = new JdbcPolicyRepositoryStore(source);
            var bootstrap = UUID.randomUUID();
            var bytes = new byte[]{1, 2, 3};
            var checksum = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            var initial = first.commit(bytes, checksum, bootstrap, "bootstrap", 0);
            first.confirmEligibility(bootstrap, initial, bootstrap);
            var operation = UUID.randomUUID();
            var revision = first.commit(bytes, checksum, operation, "operator", 1);
            assertThrows(EligibilityCorrelationException.class,
                    () -> first.confirmEligibility(operation, revision, UUID.randomUUID()));
            try (var workers = Executors.newFixedThreadPool(2)) {
                var a = workers.submit(() -> first.releaseOccurrence(operation, revision));
                var b = workers.submit(() -> other.releaseOccurrence(operation, revision));
                assertEquals(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
            }
            var observation = new JdbcPolicyRepositoryStore(source).releaseOccurrence(operation, revision);
            assertEquals(operation + ":2", observation.context());
            assertEquals("operator", observation.actorIdentity());
            assertEquals(initial, first.current().orElseThrow().revision());
            assertThrows(RevisionEligibilityPendingException.class,
                    () -> first.commit(bytes, checksum, UUID.randomUUID(), "operator", 2));
            assertThrows(EligibilityCorrelationException.class,
                    () -> other.confirmEligibility(operation, revision, UUID.randomUUID()));
            assertEquals(EligibilityConfirmationResult.CONFIRMED,
                    first.confirmEligibility(operation, revision, observation.occurrenceId()));
            assertEquals(EligibilityConfirmationResult.ALREADY_CONFIRMED,
                    other.confirmEligibility(operation, revision, observation.occurrenceId()));
            assertThrows(EligibilityCorrelationException.class,
                    () -> first.confirmEligibility(operation, revision, UUID.randomUUID()));
            assertEquals(revision, other.current().orElseThrow().revision());
        }
    }
}
