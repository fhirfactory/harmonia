/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.repository;

import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import net.fhirfactory.harmonia.kybernetes.api.domain.*;
import net.fhirfactory.harmonia.kybernetes.agent.control.*;
import net.fhirfactory.harmonia.kybernetes.central.control.*;
import net.fhirfactory.harmonia.kybernetes.central.service.*;
import net.fhirfactory.harmonia.kybernetes.central.state.ControlPlaneStateSnapshot;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;
import net.fhirfactory.harmonia.kybernetes.host.themis.ThemisIntegrityRestorationEvidence;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** K01 engineering witness. Controlled service facts and clock, real control transactions and host gate. */
public final class ClearanceWitness extends Clock implements EssentialServiceEvidenceSource {
    private Instant time = Instant.now();
    private final Set<String> paths = new HashSet<>();
    private boolean contradictory;
    private boolean stale;
    private boolean fail;
    private final ComponentIdentity self = new ComponentIdentity(new SoftwareComponentInstanceReference(
            "Harmonia", Topic.fromCanonicalName("Domain=Health.Owner=Harmonia.Service=agent"),UUID.randomUUID()),1);

    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { if (!zone.equals(getZone())) throw new IllegalArgumentException(); return this; }
    @Override public Instant instant() { return time; }

    /** Generate a full healthy service set independently of the path-specific probes. */
    @Override public List<ServiceAssessment> currentAssessments(Instant now) {
        return EssentialServiceAssessor.REQUIRED_SERVICE_IDS.stream().map(service ->
                new ServiceAssessment(service,ServiceCondition.AVAILABLE,2,2,true,now.minusMillis(5),
                        now.plusSeconds(8),Set.of("central-a","central-b"),"QUALIFIED")).toList();
    }

    /** Inject missing, failed, stale and contradictory responses for a selected path. */
    @Override public List<ServiceMemberEvidence> evidenceSince(String service,String path,long epoch,
            Instant threshold,Instant now) {
        if (fail) throw new IllegalStateException();
        if (!paths.contains(path)) return List.of();
        var result = new ArrayList<ServiceMemberEvidence>();
        for (boolean functional : contradictory ? List.of(true,false) : List.of(true))
            result.add(new ServiceMemberEvidence(service,"Harmonia","themis-central-a","observer-a",
                    functional,now.minusMillis(2),now.plusSeconds(2),true,path,stale ? epoch-1 : epoch));
        return result;
    }

    /** The isolated writer is the source of the control epoch. Operating status remains an explicit input. */
    private ControlPlaneStateSnapshot snapshot(long epoch) {
        return new ControlPlaneStateSnapshot(
                new TargetAuthoritySnapshot(null,null,ControlState.HOLD_GLOBAL,epoch,time,time.plusSeconds(6)),
                new CurrentStateSnapshot(9,time,time.plusSeconds(6),true,List.of()),time);
    }

    /** Demand actual admission, then withdrawal and a new permission after the durable clear. */
    private void exercise(JdbcControlStateStore store) throws Exception {
        var gate = new HostProcessingGate(self,this,Duration.ofSeconds(10),work->true,work->true);
        assertTrue(gate.applyAuthority(1,1,ControlState.NONE,true));
        assertTrue(gate.installGrant(grant(1)));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        var reason="THEMIS_PASSPORT_AUDIT_UNAVAILABLE";
        var id=UUID.randomUUID();
        store.recordThemisCause(id,reason,"themis-control");
        var first=store.current();
        assertEquals(2,first.controlEpoch());
        assertEquals(ControlState.HOLD_GLOBAL,first.state());
        assertTrue(gate.applyAuthority(1,2,first.state(),true));
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        var state=AuthorityState.OPERATIONAL;
        var restoration=new ThemisIntegrityRestorationEvidence(()->state,Duration.ofSeconds(4),this);
        var causes=new ThemisCauseResolutionVerifier(member->{throw new AssertionError();},Set.of("themis-a"),
                restoration,this,this);
        var verifier=new CompositeRecoveryVerifier(this,restoration,()->state,store::activeCauses,causes,this);
        var monitor=new ControlStateRecoveryMonitor(store,verifier,this);
        assertFalse(restoration.restoredSince(2));
        time=time.plusSeconds(5);
        paths.add(AuditRecoveryPath.forCause(UUID.randomUUID(),reason).path());
        assertNull(monitor.check(snapshot(2)));
        paths.add(AuditRecoveryPath.forCause(id,reason).path());
        stale=true;
        assertNull(monitor.check(snapshot(2)));
        stale=false;
        contradictory=true;
        assertNull(monitor.check(snapshot(2)));
        contradictory=false;
        fail=true;
        assertNull(monitor.check(snapshot(2)));
        fail=false;
        var expires=verifier.prepare(snapshot(2));
        assertTrue(expires.getAsBoolean());
        time=time.plusSeconds(2);
        assertFalse(expires.getAsBoolean());
        assertEquals(ControlStateResult.Status.REJECTED,store.clearAfterVerifiedRecovery(
                UUID.randomUUID(),2,"verified-recovery",expires).status());
        assertEquals(first,store.current());
        assertEquals(1,store.activeCauses().size());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        System.out.println("PASS missing, foreign occurrence, stale epoch, conflict, exception and expiry leave host held");
        var prepared=verifier.prepare(snapshot(2));
        assertTrue(prepared.getAsBoolean());
        var other=UUID.randomUUID();
        var secondReason="THEMIS_ROLE_ASSIGNMENT_AUDIT_UNAVAILABLE";
        store.recordThemisCause(other,secondReason,"themis-control");
        assertEquals(ControlStateResult.Status.REJECTED,store.clearAfterVerifiedRecovery(
                UUID.randomUUID(),2,"verified-recovery",prepared).status());
        assertEquals(2,store.activeCauses().size());
        assertFalse(restoration.restoredSince(3));
        time=time.plusSeconds(5);
        assertNull(monitor.check(snapshot(3)));
        paths.add(AuditRecoveryPath.forCause(other,secondReason).path());
        var cleared=monitor.check(snapshot(3));
        assertNotNull(cleared);
        assertEquals(ControlState.NONE,cleared.state());
        assertEquals(4,store.current().controlEpoch());
        assertTrue(store.activeCauses().isEmpty());
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.applyAuthority(1,4,ControlState.NONE,true));
        assertFalse(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        assertTrue(gate.installGrant(grant(4)));
        assertTrue(gate.evaluate(ProcessingWorkClass.NORMAL).permitted());
        System.out.println("PASS new cause fences prior decision, both proofs required, host waits for fresh grant");
    }

    /** No authority comes from the clearing receipt. The fixture supplies a separate new grant. */
    private PermissionGrant grant(long epoch) {
        return new PermissionGrant(UUID.randomUUID(),self,PermissionScope.NORMAL,1,epoch,time,time.plusSeconds(10));
    }

    /** Only the disposable mapped writer is used. */
    public static void main(String[] args) throws Exception {
        try(var db=new PostgreSQLContainer(DockerImageName.parse("postgres:16.5")).withPassword(UUID.randomUUID().toString())){
            db.start();
            var data=new PGSimpleDataSource();
            data.setURL(db.getJdbcUrl()); data.setUser(db.getUsername()); data.setPassword(db.getPassword());
            data.setConnectTimeout(3); data.setSocketTimeout(10);
            var pg=new AuthoritativePostgres(data);
            var witness=new ClearanceWitness();
            new JdbcTargetRevisionStore(pg,new TargetXmlCodec(),witness,Duration.ofSeconds(5)).initializeSchema();
            witness.exercise(new JdbcControlStateStore(pg,witness));
        }
    }
}
