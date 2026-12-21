/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.file.Path;
import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.fhirfactory.harmonia.kybernetes.central.control.KybernetesThemisControlSink;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlState;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Repeat one lost acknowledgement in a fresh JVM. The parent supplies the test operation ID, not a production signal transport. */
public final class ControlWitness {
    private static final String REASON = "THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE";
    private static final Clock CLOCK = Clock.systemUTC();

    /** Start two independent receiving processes against the same isolated authoritative schema. */
    public static void main(String[] args) throws Exception {
        if (args.length != 0) {
            receive(args[0].equals("first"));
            return;
        }
        try (var db = new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                .withPassword(UUID.randomUUID().toString())) {
            db.start();
            var pg = new AuthoritativePostgres(source(db.getJdbcUrl(),db.getUsername(),db.getPassword()));
            new JdbcTargetRevisionStore(pg,new TargetXmlCodec(),CLOCK,Duration.ofSeconds(5)).initializeSchema();
            var store = new JdbcControlStateStore(pg,CLOCK);
            // Rehearse the additive migration on the disposable fixture only.
            var old = UUID.randomUUID();
            store.recordThemisCause(old,"THEMIS_PASSPORT_AUDIT_UNAVAILABLE","themis-control");
            try (var c = source(db.getJdbcUrl(),db.getUsername(),db.getPassword()).getConnection();
                 var sql = c.createStatement()) {
                sql.execute("ALTER TABLE kybernetes_control_operation DROP COLUMN themis_reason");
            }
            var installer = new JdbcTargetRevisionStore(pg,new TargetXmlCodec(),CLOCK,Duration.ofSeconds(5));
            installer.initializeSchema();
            installer.initializeSchema();
            assertEquals(ControlStateResult.Status.REJECTED,
                    store.recordThemisCause(old,"THEMIS_PASSPORT_AUDIT_UNAVAILABLE","themis-control").status());
            assertEquals(1,store.activeCauses().size());
            assertEquals(ControlStateResult.Status.APPLIED,store.clearAfterVerifiedRecovery(UUID.randomUUID(),
                    store.current().controlEpoch(),"test-recovery",()->true).status());
            System.out.println("PASS historical request without proven cause withheld, schema reinstallation safe");
            var id = UUID.randomUUID();
            assertTrue(store.activeCauses().isEmpty());
            for (var role : List.of("first","repeat")) {
                var child = new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),
                        "-cp",System.getProperty("java.class.path"),ControlWitness.class.getName(),role)
                        .inheritIO().redirectInput(ProcessBuilder.Redirect.PIPE).start();
                try {
                    try (var output = new DataOutputStream(child.getOutputStream())) {
                        output.writeUTF(db.getJdbcUrl());
                        output.writeUTF(db.getUsername());
                        output.writeUTF(db.getPassword());
                        output.writeUTF(id.toString());
                    }
                    assertTrue(child.waitFor(15,TimeUnit.SECONDS));
                    assertEquals(0,child.exitValue());
                } finally {
                    if (child.isAlive()) child.destroyForcibly();
                }
                assertEquals(ControlState.HOLD_GLOBAL,store.current().state());
                assertEquals(4,store.current().controlEpoch());
                var causes = store.activeCauses();
                assertEquals(1,causes.size());
                var active = causes.getFirst();
                assertEquals(id,active.causeId());
                assertEquals(REASON,active.reasonCode());
                assertEquals(ControlCause.Source.THEMIS,active.source());
                System.out.println("PASS role="+role+" idempotent epoch=4 attributed Themis cause=1 HOLD_GLOBAL");
            }
        }
    }

    /** Fail notification after the durable operation. Repeat the exact operation and reject a changed reason. */
    private static void receive(boolean first) throws Exception {
        var input = new DataInputStream(System.in);
        var pg = new AuthoritativePostgres(source(input.readUTF(),input.readUTF(),input.readUTF()));
        var id = UUID.fromString(input.readUTF());
        var controls = new JdbcControlStateStore(pg,CLOCK);
        var invalidations = new AtomicInteger();
        var attempts = new AtomicInteger();
        var sink = new KybernetesThemisControlSink("central-a",controls,()->1L,()->1L,notice->{
            assertEquals(1,invalidations.get());
            assertEquals(4,notice.controlEpoch());
            attempts.incrementAndGet();
            if (first) throw new IllegalStateException("Controlled loss");
        },invalidations::incrementAndGet,CLOCK);
        if (first) {
            var error = assertThrows(IllegalStateException.class,()->sink.request(id,ControlSignal.HOLD_GLOBAL,REASON));
            assertEquals("THEMIS_HOLD_PERSISTED_NOTICE_UNDELIVERED",error.getMessage());
        } else {
            sink.request(id,ControlSignal.HOLD_GLOBAL,REASON);
            assertThrows(IllegalStateException.class,()->sink.request(id,ControlSignal.HOLD_GLOBAL,"THEMIS_ROLE_ASSIGNMENT_AUDIT_UNAVAILABLE"));
        }
        assertThrows(IllegalArgumentException.class,()->sink.request(id,ControlSignal.SYSTEM_HALT,REASON));
        assertEquals(1,attempts.get());
        assertEquals(1,invalidations.get());
    }

    /** Test-only database routing with explicit connection bounds. */
    private static PGSimpleDataSource source(String url,String user,String password) {
        var data = new PGSimpleDataSource();
        data.setURL(url);
        data.setUser(user);
        data.setPassword(password);
        data.setConnectTimeout(3);
        data.setSocketTimeout(10);
        return data;
    }
}
