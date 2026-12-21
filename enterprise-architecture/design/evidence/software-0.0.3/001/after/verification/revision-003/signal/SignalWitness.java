/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.central.control;

import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import net.fhirfactory.harmonia.themis.central.bootstrap.*;
import net.fhirfactory.harmonia.themis.central.operation.*;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.kleio.persistence.BootstrapWitness;
import net.fhirfactory.harmonia.themis.central.journal.FileOccurrenceJournal;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import java.net.ServerSocket;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import net.fhirfactory.harmonia.kybernetes.agent.mesh.JGroupsAgentStateListener;
import net.fhirfactory.harmonia.kybernetes.api.domain.*;
import net.fhirfactory.harmonia.kybernetes.api.security.*;
import net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralConfiguration.AgentProvisioning;
import net.fhirfactory.harmonia.kybernetes.central.mesh.JGroupsCentralMesh;
import net.fhirfactory.harmonia.kybernetes.central.repository.*;
import net.fhirfactory.harmonia.kybernetes.central.synkrisis.TargetXmlCodec;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.distribution.ClusterPolicy;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** Independent reporting JVMs reopen one producer volume. Only setup inputs pass through private pipes. */
public final class SignalWitness {
    static final Clock CLOCK=Clock.systemUTC();
    static final Duration SKEW=Duration.ofMillis(50), AGE=Duration.ofSeconds(60);
    static final String NODE="themis-a", REASON="THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE";
    static final CanonicalJsonCodec JSON=new CanonicalJsonCodec();

    static JGroupsTransportConfiguration config(int port,int peer,Path key) {
        return new JGroupsTransportConfiguration("127.0.0.1", port,
                List.of("127.0.0.1[" + port + "]", "127.0.0.1[" + peer + "]"),
                List.of("127.0.0.1/" + port, "127.0.0.1/" + peer), key.toString(),
                "JCEKS","themis-jgroups-test-password","themis-test");
    }

    static Map<String,String> members(int first,int spare) {
        return Map.of("127.0.0.1/"+first,"central-a","127.0.0.1/"+spare,"central-b");
    }

    public static void main(String[] args) throws Exception {
        if(args.length>0) { sender(args[0].equals("initial")); return; }
        Path work=Files.createTempDirectory(Path.of(System.getProperty("java.io.tmpdir")),"control-");
        ClusterPolicy.run(work,policy -> exercise(work,policy));
    }

    static void exercise(Path work,ClusterPolicy.Distribution policy) throws Exception {
        int a,b,c;
        try(var one=new ServerSocket(0);var two=new ServerSocket(0);var spare=new ServerSocket(0)){
            a=one.getLocalPort(); b=two.getLocalPort(); c=spare.getLocalPort();
        }
        String group="integrity-"+UUID.randomUUID();
        var setup=new ByteArrayOutputStream();
        policy.send(new DataOutputStream(setup),0);
        var directory=Files.createDirectory(work.resolve("custody"),
                java.nio.file.attribute.PosixFilePermissions.asFileAttribute(
                        java.nio.file.attribute.PosixFilePermissions.fromString("rwx------")));
        var key=KeyGenerator.getInstance("AES").generateKey();
        var origin=new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Themis"),UUID.randomUUID());
        var identity=policy.credentials().getFirst().passport().identityId();
        try(var db=new PostgreSQLContainer(DockerImageName.parse("postgres:16.5")).withPassword(UUID.randomUUID().toString());
            var local=ClusterPolicy.receive(new DataInputStream(new ByteArrayInputStream(setup.toByteArray())),0);
            var central=new JGroupsCentralMesh("central-a",group,members(a,c),config(a,b,policy.file()),JSON,
                    ForkJoinPool.commonPool(),notice->fail())){
            db.start();
            var data=new PGSimpleDataSource();
            data.setURL(db.getJdbcUrl()); data.setUser(db.getUsername()); data.setPassword(db.getPassword());
            data.setConnectTimeout(3); data.setSocketTimeout(10);
            var pg=new AuthoritativePostgres(data);
            new JdbcTargetRevisionStore(pg,new TargetXmlCodec(),CLOCK,Duration.ofSeconds(5)).initializeSchema();
            var controls=new JdbcControlStateStore(pg,CLOCK);
            var sink=new KybernetesThemisControlSink("central-a",controls,()->1L,()->1L,
                    central::publish,()->{},CLOCK);
            var satellite=local.satellite();
            var pep=new KybernetesThemisAuthorizer(satellite.localAuthoriser(),satellite.operations(),CLOCK);
            var scope=new ThemisIntegrityReceiver.Scope("Harmonia","scope",Set.of(NODE),
                    Map.of(identity,new AgentProvisioning(NODE,Set.of(origin),Set.of("report"))),SKEW,AGE);
            var receiver=new ThemisIntegrityReceiver(scope,pep,sink,CLOCK);
            var calls=new AtomicInteger();
            central.installIntegrityHandler((token,report)->{
                int n=calls.incrementAndGet();
                if(n==1)throw new IllegalStateException("Drop before admission");
                var result=receiver.receive(SignedPassportHeaderCodec.decode(token,satellite.passportCodec()::decode),report);
                if(n==2)throw new IllegalStateException("Drop receipt after durable handling");
                return result;
            });
            central.start();
            // The disposable policy repository has its own schema, distinct from control and reporting policy.
            try (var c1=data.getConnection(); var ddl=c1.createStatement()) {
                ddl.execute("CREATE SCHEMA origin_policy");
            }
            UUID occurrence=null;
            for(String stage:List.of("initial","restart")){
                var child=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),
                        "-cp",System.getProperty("java.class.path"),SignalWitness.class.getName(),stage)
                        .inheritIO().redirectInput(ProcessBuilder.Redirect.PIPE).start();
                try {
                    try(var out=new DataOutputStream(child.getOutputStream())){
                        policy.send(out,2);
                        out.writeUTF(SignedPassportHeaderCodec.encode(policy.credentials().getFirst()));
                        out.writeUTF(db.getJdbcUrl()); out.writeUTF(db.getUsername()); out.writeUTF(db.getPassword());
                        out.writeUTF(directory.toString()); out.writeUTF(Base64.getEncoder().encodeToString(key.getEncoded()));
                        out.writeUTF(group); out.writeUTF(origin.toCanonicalString()); out.writeUTF(policy.file().toString());
                        out.writeInt(a);out.writeInt(b);out.writeInt(c);
                    }
                    assertTrue(child.waitFor(45,TimeUnit.SECONDS));
                    assertEquals(0,child.exitValue());
                }finally{if(child.isAlive())child.destroyForcibly();}
                assertEquals(ControlState.HOLD_GLOBAL,controls.current().state());
                assertEquals(2,controls.current().controlEpoch());
                assertEquals(1,controls.activeCauses().size());
                var cause=controls.activeCauses().getFirst();
                if(occurrence==null)occurrence=cause.causeId();
                assertEquals(occurrence,cause.causeId());
                assertEquals(REASON,cause.reasonCode());
                try(var storage=new IntegrityCustody(directory,key)){
                    assertEquals(stage.equals("initial")?1:0,storage.outstanding().size());
                    if(!storage.outstanding().isEmpty())assertEquals(occurrence,storage.outstanding().getFirst().occurrence());
                }
                System.out.println("PASS "+stage+" single attributed hold epoch=2, no halt, custody checked");
            }
            assertEquals(3,calls.get());
        }
    }

    static void sender(boolean initial) throws Exception {
        var in=new DataInputStream(System.in);
        try(var local=ClusterPolicy.receive(in,2)){
            var satellite=local.satellite();
            var passport=SignedPassportHeaderCodec.decode(in.readUTF(),satellite.passportCodec()::decode);
            var data=new PGSimpleDataSource();
            data.setURL(in.readUTF()); data.setUser(in.readUTF()); data.setPassword(in.readUTF());
            data.setCurrentSchema("origin_policy");
            data.setConnectTimeout(3); data.setSocketTimeout(10);
            Path directory=Path.of(in.readUTF());
            var key=new SecretKeySpec(Base64.getDecoder().decode(in.readUTF()),"AES");
            var group=in.readUTF();
            var origin=SoftwareComponentInstanceReference.fromCanonicalString(in.readUTF());
            var file=Path.of(in.readUTF());
            int a=in.readInt(),b=in.readInt(),c=in.readInt();
            try(var storage=new IntegrityCustody(directory,key);
                var mesh=new JGroupsAgentStateListener(NODE,group,config(b,a,file),members(a,c),JSON,
                        ForkJoinPool.commonPool(),notice->{})){
                mesh.start();
                var original=new java.util.concurrent.atomic.AtomicReference<ThemisIntegrityReport>();
                if(!initial)original.set(storage.outstanding().getFirst());
                var owner=new ProvisionedIntegrityHost.Owner(){
                    public ThemisIntegrityReport original(UUID id,String reason){
                        if(original.get()==null){
                            assertTrue(initial);
                            var now=CLOCK.instant();
                            original.set(new ThemisIntegrityReport(id,origin,NODE,"scope",reason,UUID.randomUUID(),now,now.plus(AGE)));
                        }
                        return original.get();
                    }
                    public boolean permitted(ThemisIntegrityReport report,String destination){return destination.equals("central-a");}
                    public void escalate(UUID occurrence){fail("Premature escalation");}
                    public void acknowledge(UUID id,long epoch){assertEquals(2,epoch);}
                };
                var host=new ProvisionedIntegrityHost(passport.passport().identityId(),NODE,"scope","central-a",origin,
                        owner,()->passport,(destination,report,credential)->mesh.report(report,credential.passport().identityId(),
                        SignedPassportHeaderCodec.encode(credential),destination,Duration.ofSeconds(3)));
                var pep=new KybernetesThemisAuthorizer(satellite.localAuthoriser(),satellite.operations(),CLOCK);
                var port=new ThemisIntegritySender(storage,host,pep,CLOCK,SKEW,AGE,net.fhirfactory.harmonia.kleio.core.AuditTiming.supplied(),(signal,reason)->fail());
                checkGate(initial, data, directory, port);
            }
        }
    }


    /** Only the synthetic repository in the mapped test container is changed by this controlled fault. */
    private static void checkGate(boolean initial, PGSimpleDataSource data, Path directory,
                                  ThemisIntegritySender port) throws Exception {
        var policy=BootstrapWitness.bootstrapPolicyContent();
        var codec=new PolicyRepositoryCodec(JSON);
        var store=new JdbcPolicyRepositoryStore(data);
        var validator=new PolicyValidator();
        if(initial){
            store.initialize();
            UUID operation=UUID.randomUUID();
            var revision=store.commit(codec.encode(policy),codec.sha256(policy),operation,"fixture",0);
            // The controlled initial Bootstrap completion uses the operation identity.
            store.confirmEligibility(operation,revision,operation);
        }
        var requests=new BootstrapOperationRequestFactory("central-bootstrap-live",CLOCK);
        var journal=new FileOccurrenceJournal(directory.getParent().resolve("unused-"+UUID.randomUUID()),
                new java.security.SecureRandom().generateSeed(32),JSON);
        var permission=ProcessingPermissionSource.scoped(()->initial,()->true,ignored->false);
        var authority=new BootstrapAuthority(token->{throw new AssertionError();},Set.of("synthetic"),
                policy,"bootstrap-role",requests.adjudicator(validator),store,codec,validator,journal,port,permission,CLOCK);
        authority.completeBootstrap();
        var probe=new RepositoryAuthorityProbe(store,codec,validator,List.of());
        var gate=new CentralOperationalGate(authority,permission,true,probe::health,port);
        if(initial) {
            assertTrue(gate.completeStartup());
            assertTrue(gate.permitsNormalOperation());
            try(var connection=data.getConnection(); var fault=connection.prepareStatement(
                    "UPDATE origin_policy.themis_policy_revision SET canonical_content=? WHERE revision_number=1")){
                fault.setBytes(1,new byte[]{0});
                assertEquals(1,fault.executeUpdate());
                assertFalse(gate.permitsNormalOperation());
                var original=port.pendingIntegrityProbe().orElseThrow();
                // Keep the fault active until the second dispatch so a healthy probe cannot
                // perform an additional reconciliation before the process-loss barrier.
                assertFalse(gate.permitsNormalOperation());
                assertEquals(original,port.pendingIntegrityProbe().orElseThrow());
                fault.setBytes(1,codec.encode(policy));
                assertEquals(1,fault.executeUpdate());
                System.out.println("PASS healthy to integrity denial, then local denial through both lost deliveries");
            }
        } else {
            assertTrue(port.pendingIntegrityProbe().isPresent());
            long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(8);
            while(!gate.completeStartup()){
                assertFalse(gate.permitsNormalOperation());
                assertTrue(System.nanoTime()<end);
                Thread.sleep(50);
            }
            assertTrue(port.pendingIntegrityProbe().isEmpty());
            assertFalse(gate.permitsNormalOperation());
            System.out.println("PASS replacement reconciles before startup and still lacks normal permission");
        }
    }
}
