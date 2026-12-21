/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.distribution;

import static net.fhirfactory.harmonia.themis.central.distribution.ThemisCentralSatelliteSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource.EssentialOperation;
import net.fhirfactory.harmonia.themis.central.identity.KeycloakProviderFixture;
import net.fhirfactory.harmonia.themis.central.operation.*;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessage.*;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/** K03 isolated production management effects. Host permissions and acknowledgement boundary are controlled. */
public final class RestrictedWitness {
    private static final String CENTRAL="central-a";
    private static final String ROLE="role.themis-administrator";

    /** Deliver through the production envelope and require exact request correlation. */
    private static CentralManagementMessage invoke(ThemisCentralManagementTestSupport.Management service,
            CentralManagementMessage request) {
        var reply=new AtomicReference<byte[]>();
        service.first().handle(service.codec().encode(request),reply::set);
        var result=service.codec().decode(reply.get());
        assertEquals(request.requestId(),result.requestId());
        return result;
    }

    /** A generic failure or a missing observation cannot stand in for a denial. */
    private static void denied(CentralManagementMessage response) {
        assertEquals("OPERATION_NOT_PERMITTED",assertInstanceOf(Failure.class,response).safeReasonCode());
    }

    /** Verify both sides of a designation change against an independently checked Passport lifecycle. */
    public static void main(String[] args) throws Exception {
        var root=Files.createTempDirectory(Path.of(System.getProperty("java.io.tmpdir")),"restricted-");
        try (var keys=KeycloakProviderFixture.start();
             var db=new PostgreSQLContainer(DockerImageName.parse("postgres:16.5"))
                     .withDatabaseName("themis").withUsername("themis").withPassword(DB_PASSWORD)) {
            db.start();
            var f=createCentralFixture(db,root,keys.verifier,keys.bootstrapEvidence,keys.userEvidence,
                    keys.administratorEvidence,keys.userEvidence);
            var normal=new AtomicBoolean(true);
            var essential=new AtomicBoolean(true);
            var selected=new AtomicReference<EssentialOperation>();
            var permission=ProcessingPermissionSource.scoped(normal::get,essential::get,op->op==selected.get());
            var probe=new RepositoryAuthorityProbe(f.store,f.repositoryCodec,f.validator,List.of());
            var gate=new CentralOperationalGate(f.bootstrapAuthority,permission,true,probe::health,(signal,reason)->fail());
            assertTrue(gate.completeStartup());
            var control=ThemisCentralSatelliteIntegritySupport.operationalGates(f);
            var service=ThemisCentralManagementTestSupport.create(f,keys.verifier,gate,control.second());
            var verifier=new PassportVerifier(()->f.trustAnchors,f.passportCodec,f.signatures,f.ledger,Clock.systemUTC());
            var token=keys.administratorEvidence;
            var current=assertInstanceOf(PassportResult.class,invoke(service,
                    new IssuePassport(CENTRAL,UUID.randomUUID(),token,ROLE,300))).passport();
            assertTrue(verifier.verify(current).valid());
            normal.set(false);
            assertFalse(gate.permitsNormalOperation());
            denied(invoke(service,new IssuePassport(CENTRAL,UUID.randomUUID(),token,ROLE,300)));
            denied(invoke(service,new ReadSnapshot(CENTRAL,UUID.randomUUID(),current)));
            selected.set(EssentialOperation.POLICY_SNAPSHOT);
            assertInstanceOf(SnapshotResult.class,invoke(service,new ReadSnapshot(CENTRAL,UUID.randomUUID(),current)));
            denied(invoke(service,new RenewPassport(CENTRAL,UUID.randomUUID(),current,token,300)));
            assertTrue(verifier.verify(current).valid());
            System.out.println("PASS signed snapshot only under designation, routine issue and unrelated renewal denied");
            selected.set(EssentialOperation.PASSPORT_RENEWAL);
            essential.set(false);
            denied(invoke(service,new RenewPassport(CENTRAL,UUID.randomUUID(),current,token,300)));
            assertTrue(verifier.verify(current).valid());
            essential.set(true);
            var renewed=assertInstanceOf(PassportResult.class,invoke(service,
                    new RenewPassport(CENTRAL,UUID.randomUUID(),current,token,300))).passport();
            assertTrue(verifier.verify(renewed).valid());
            denied(invoke(service,new RevokePassport(CENTRAL,UUID.randomUUID(),renewed,token,"OPERATOR_REQUEST")));
            assertTrue(verifier.verify(renewed).valid());
            selected.set(EssentialOperation.PASSPORT_REVOCATION);
            assertInstanceOf(CommandResult.class,invoke(service,
                    new RevokePassport(CENTRAL,UUID.randomUUID(),renewed,token,"OPERATOR_REQUEST")));
            assertFalse(verifier.verify(renewed).valid());
            assertFalse(gate.permitsNormalOperation());
            System.out.println("PASS essential permission withdrawal, renewal and scoped revocation independently observed");
        }
    }
}
