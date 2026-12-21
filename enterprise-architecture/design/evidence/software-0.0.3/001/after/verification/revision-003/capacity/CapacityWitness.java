/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import net.fhirfactory.harmonia.kleio.core.*;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;

/**
 * Bound execution on a single isolated PostgreSQL target. Two actual admission
 * controllers, one shared schema, synthetic source facts and no transport.
 * This exercises the writer and scheduling cost, never deployment feasibility.
 */
public final class CapacityWitness {
    private static final AuditTiming SETTINGS = AuditTiming.supplied();

    /** Attempt duplicate ownership with independent connections then prove credit reuse after rollback. */
    private static void checkFences() throws Exception {
        var work = CentralCapacity.Work.LIVE;
        try (var first = dataSource.getConnection(); var second = dataSource.getConnection();
             var a = new CentralCapacity(SETTINGS,0,2,()->true).enter(work,1);
             var b = new CentralCapacity(SETTINGS,0,2,()->true).enter(work,1);
             var c = new CentralCapacity(SETTINGS,1,2,()->true).enter(work,1)) {
            first.setAutoCommit(false);
            second.setAutoCommit(false);
            a.fence(first);
            c.fence(second);
            var error = assertThrows(SQLException.class,()->b.fence(second));
            assertEquals("Credit already held",error.getMessage());
            first.rollback();
            b.fence(second);
            second.rollback();
            System.out.println("PASS duplicate writer credit refused, independent share admitted, rollback released");
        }
    }

    /** Distinct synthetic origins determine workload independently of the parcel's content. */
    private static final class Host implements AuditCentral.Authority {
        private final Map<UUID,CentralCapacity.Work> members = new HashMap<>();
        private final Map<UUID,AuditOperation> records = new ConcurrentHashMap<>();

        /** Admit only the preassigned operation for each test event. */
        @Override public AuditCentral.Admission admit(UUID peer, AuditParcel source) {
            if (!members.containsKey(peer)) throw new SecurityException();
            return new AuditCentral.Admission(DETECTOR,records.get(source.getIdentifier()));
        }
        /** Select one independently configured class per peer. */
        @Override public CentralCapacity.Work workload(UUID peer, AuditCentral.Admission a, AuditParcel source) {
            return members.get(peer);
        }
        /** Do not accept a result attributed to a different occurrence. */
        @Override public boolean confirm(UUID peer, AuditCentral.Admission a, AuditParcel stored) {
            return members.containsKey(peer) && a.operation().equals(records.get(stored.getIdentifier()));
        }
    }

    /** All threads share the same two production controllers, with fixed membership. */
    public static void main(String[] args) throws Exception {
        start();
        try {
            checkFences();
            Host host = new Host();
            var peers = new ArrayList<UUID>();
            for (int i=0;i<24;i++) {
                var peer = UUID.randomUUID();
                peers.add(peer);
                host.members.put(peer,CentralCapacity.Work.values()[i%3]);
            }
            var providers = new ArrayList<AuditCentral>();
            for (int i=0;i<2;i++) {
                var store = new PostgreSqlAuditEventStore(dataSource,component("central",i+1),new AuditEventMapper());
                providers.add(new AuditCentral(store,host,new CentralCapacity(SETTINGS,i,2,()->true)));
            }
            var times = new ConcurrentHashMap<CentralCapacity.Work,Queue<Long>>();
            for (var work : CentralCapacity.Work.values()) times.put(work,new ConcurrentLinkedQueue<>());
            var failures = new ConcurrentHashMap<AuditPersistenceResult.FailureCode,LongAdder>();
            var barrier = new CyclicBarrier(peers.size());
            var results = new ArrayList<Future<Void>>();
            long start = System.nanoTime();
            try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
                for (int i=0;i<peers.size();i++) {
                    var peer = peers.get(i);
                    var provider = providers.get(i%2);
                    results.add(pool.submit(()-> {
                        barrier.await(5,TimeUnit.SECONDS);
                        for (int j=0;j<250;j++) {
                            var id = UUID.randomUUID();
                            var op = new AuditOperation(id,"synthetic","load-assignment",null,null,null,null,null,null);
                            host.records.put(id,op);
                            byte[] payload = new byte[j%5==0 ? 65536 : 1024];
                            new Random(j).nextBytes(payload);
                            var source = parcel(id,payload,Map.of());
                            long begin = System.nanoTime();
                            var result = provider.establish(peer,op.binding(),source);
                            if (result.confirms(source)) {
                                times.get(host.members.get(peer)).add(System.nanoTime()-begin);
                            } else failures.computeIfAbsent(result.failureCode().orElseThrow(),k->new LongAdder()).increment();
                        }
                        return null;
                    }));
                }
                for (var result : results) result.get(60,TimeUnit.SECONDS);
            }
            double seconds = (System.nanoTime()-start)/1e9;
            int confirmed = 0;
            for (var entry : times.entrySet()) {
                var samples = entry.getValue().stream().sorted().toList();
                int n = samples.size();
                assertTrue(n>0);
                confirmed += n;
                System.out.printf(Locale.ROOT,"Observed %s confirmed=%d p50Ms=%.2f p95Ms=%.2f maxMs=%.2f%n",
                        entry.getKey(),n,samples.get((n-1)/2)/1e6,samples.get((int)Math.ceil(n*.95)-1)/1e6,samples.getLast()/1e6);
            }
            System.out.printf(Locale.ROOT,"Observed attempts=6000 seconds=%.3f confirmedPerSecond=%.2f other=%s%n",
                    seconds,confirmed/seconds,failures);
            assertEquals(6000,confirmed+failures.values().stream().mapToInt(LongAdder::intValue).sum());
            try (var c = readerDataSource.getConnection(); var sql = c.createStatement();
                 var rows = sql.executeQuery("SELECT (SELECT count(*) FROM kleio.audit_context),count(*) FROM kleio.audit_value")) {
                assertTrue(rows.next());
                System.out.printf("Observed Context=%d Value=%d confirmed=%d%n",rows.getInt(1),rows.getInt(2),confirmed);
                assertEquals(rows.getInt(1),rows.getInt(2));
                assertEquals(confirmed, rows.getInt(1));
                assertTrue(failures.keySet().stream().allMatch(k -> k == AuditPersistenceResult.FailureCode.DISPATCH_FULL));
            }
        } finally {
            stop();
        }
    }
}
