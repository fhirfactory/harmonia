/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.util.UUID;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Exercise the distributed fixture's PostgreSQL observation separately from Echo delivery and signing. */
public final class EchoReplayOracle {
    /** Use fixed synthetic byte strings only to distinguish equal and unequal stored copies. */
    public static void main(String[] args) throws Exception {
        try (var db = new PostgreSQLContainer("postgres:16.5").withUsername(CentralProcessHaSupport.DB_USER)
                .withPassword(UUID.randomUUID().toString()).withDatabaseName(CentralProcessHaSupport.DB_NAME)) {
            db.start();
            KybernetesDistributedTestSupport.applyEchoSchemaAndMigration(db);
            var source = new PGSimpleDataSource();
            source.setURL(db.getJdbcUrl());
            source.setUser(db.getUsername());
            source.setPassword(db.getPassword());
            try (var connection = source.getConnection();
                 var insert = connection.prepareStatement("""
                         INSERT INTO logging.log_event(event_id, originating_node_id, occurred_at, severity,
                           component, operation, classification, source_signature, source_signature_format, source_provenance)
                         VALUES (?, ?, '2026-01-02T00:00:00Z', 'INFO', 'TEST', ?, 'SYNTHETIC', ?, 3, 'SIGNED')
                         """)) {
                for (boolean changeSignature : new boolean[]{false, true}) {
                    var id = UUID.randomUUID();
                    insert.setObject(1, id);
                    insert.setObject(2, UUID.randomUUID());
                    insert.setString(3, "FIRST");
                    byte[] bytes = new byte[64];
                    insert.setBytes(4, bytes);
                    insert.executeUpdate();
                    insert.executeUpdate();
                    KybernetesDistributedTestSupport.awaitStoredSignedEvent(source, id);
                    if (changeSignature) {
                        bytes[0] = 1;
                        insert.setBytes(4, bytes);
                    } else {
                        insert.setString(3, "OTHER");
                    }
                    insert.executeUpdate();
                    var failure = assertThrows(IllegalStateException.class,
                            () -> KybernetesDistributedTestSupport.awaitStoredSignedEvent(source, id));
                    if (!"Unsigned or conflicting Echo event copies".equals(failure.getMessage())) {
                        throw failure;
                    }
                }
            }
        }
        System.out.println("PASS duplicate rows with identical fields accepted, operation and signature conflicts rejected");
    }
}
