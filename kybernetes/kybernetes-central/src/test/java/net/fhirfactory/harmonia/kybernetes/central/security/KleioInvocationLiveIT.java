/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.security;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import net.fhirfactory.harmonia.kybernetes.central.control.*;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.kybernetes.api.security.*;
import net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralConfiguration.AgentProvisioning;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import java.util.*;
import net.fhirfactory.harmonia.kleio.core.AuditInvocationAuthority;
import net.fhirfactory.harmonia.kleio.core.AuditPolicySession;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement;
import net.fhirfactory.harmonia.kleio.core.AuditInvocationAuthority.Purpose;
import net.fhirfactory.harmonia.kybernetes.host.themis.GovernedKybernetesVocabulary;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Real Passport service, signed snapshots, local Satellite and PostgreSQL.
 * The fixture delivers currency through a controlled in-process channel.
 * No claim of independent Central process or deployed capture is made here.
 */
class KleioInvocationLiveIT extends HostAuthorisationFixture {
    static final String REPORT = "role.integrity-only";
    static final String SUBMIT = "role.capture-only";
    static final String IMPORT = "role.import-only";
    static final AuditInvocationAuthority INVOCATIONS = new AuditInvocationAuthority(
            GovernedKybernetesVocabulary.governedCatalogue(), CLOCK, "themis-central-a");

    /** Retain the two existing roles unchanged and issue three narrow grants to separate test identities. */
    static PolicyRepositoryContent withCaptureRoles(PolicyRepositoryContent original) {
        var items = new HashMap<>(original.profileItems());
        var profiles = new HashMap<>(original.profiles());
        var roles = new HashMap<>(original.roles());
        var catalogue = GovernedKybernetesVocabulary.governedCatalogue();
        for (String id : List.of(SUBMIT, IMPORT, REPORT)) {
            var definition = catalogue.find(id.equals(SUBMIT) ? "kleioSubmit"
                    : id.equals(IMPORT) ? "kleioJournalImport" : "kybernetesThemisIntegrityReport").orElseThrow();
            var raw = item("item." + id, List.of(mask(definition.concept())), List.of(mask(definition.function())));
            var scoped = new AuthorisationProfileItem(raw.id(), raw.name(), raw.securityConcerns(),
                    raw.grantedPrivileges(), raw.strategy(), List.of(definition.contextId()));
            items.put(scoped.id(), scoped);
            var profile = new AuthorisationProfile("profile." + id, id, List.of(scoped.id()), List.of());
            profiles.put(profile.id(), profile);
            roles.put(id, new Role(id, id, List.of(), List.of(profile.id())));
        }
        return new PolicyRepositoryContent("software-0.0.3", original.policies(), items, profiles, roles,
                original.roleRetrievalScopes());
    }

    /** A trusted invocation is necessary even with a valid Passport, known context and exact selectors. */
    @Test @Timeout(60)
    void inverseGrantsAndRevocation() {
        var submit = passports.issue(keycloak.userEvidence, SUBMIT, Duration.ofMinutes(5));
        var importing = passports.issue(keycloak.administratorEvidence, IMPORT, Duration.ofMinutes(5));
        var legacy = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(5));
        var local = agentHost.localAuthoriser();
        for (Purpose purpose : Purpose.values()) {
            assertEquals(purpose == Purpose.SUBMISSION, INVOCATIONS.decide(local, submit, purpose).permits());
            assertEquals(purpose == Purpose.JOURNAL_IMPORT, INVOCATIONS.decide(local, importing, purpose).permits());
            assertFalse(INVOCATIONS.decide(local, legacy, purpose).permits());
        }
        var sender = new AuditPolicySession(INVOCATIONS, local, () -> submit, CLOCK);
        var custodian = new AuditPolicySession(INVOCATIONS, local, () -> importing, CLOCK);
        var facts = new AuditEnforcement.Facts(UUID.randomUUID(), CLOCK.instant().plusSeconds(30),
                AuditEnforcement.Capability.AVAILABLE, AuditEnforcement.Verdict.PERMIT,
                AuditEnforcement.Obligation.ARCHITECTURAL, true, true, true, false, true, true, true);
        assertEquals(AuditEnforcement.Path.SUBMISSION, sender.verify(facts, false));
        assertThrows(SecurityException.class, () -> sender.verify(facts, true));
        assertThrows(SecurityException.class, () -> custodian.verify(facts, false));
        assertEquals(AuditEnforcement.Path.JOURNAL_IMPORT, custodian.verify(facts, true));
        var forged = GovernedKybernetesVocabulary.governedCatalogue().request("kleioSubmit",
                UUID.randomUUID(), CLOCK.instant(), "themis-central-a");
        assertFalse(local.authorise(submit, forged).permits());
        passports.revoke(submit, keycloak.userEvidence, "OPERATOR_REQUEST");
        await(() -> !INVOCATIONS.decide(local, submit, Purpose.SUBMISSION).permits(), "revoked capture authority");
        assertThrows(SecurityException.class, () -> sender.verify(facts, false));
        assertEquals(AuditEnforcement.Path.JOURNAL_IMPORT, custodian.verify(facts, true));
    }

    /** Exercise both local Satellites, durable hold, crash between commit and acknowledgement and exact recovery. */
    @Test @Timeout(60)
    void attributableRepositoryReport(@org.junit.jupiter.api.io.TempDir java.nio.file.Path volume,
            @org.junit.jupiter.api.io.TempDir java.nio.file.Path tlsDirectory) throws Exception {
        var credential = passports.issue(keycloak.userEvidence, REPORT, Duration.ofMinutes(5));
        var legacy = passports.issue(keycloak.userEvidence, ROLE_AGENT, Duration.ofMinutes(5));
        var operator = passports.issue(keycloak.administratorEvidence, ROLE_OPERATOR, Duration.ofMinutes(5));
        var sender = new KybernetesThemisAuthorizer(agentHost.localAuthoriser(), agentHost.operations(), CLOCK);
        for (var pep : List.of(sender, centralPep)) {
            assertTrue(pep.permits(credential, KybernetesOperation.THEMIS_INTEGRITY_REPORT));
            assertFalse(pep.permits(credential, KybernetesOperation.GLOBAL_HOLD));
            assertFalse(pep.permits(credential, KybernetesOperation.GLOBAL_RECOVERY));
            assertFalse(pep.permits(operator, KybernetesOperation.THEMIS_INTEGRITY_REPORT));
            assertFalse(pep.permits(legacy, KybernetesOperation.THEMIS_INTEGRITY_REPORT));
        }
        var tls = net.fhirfactory.harmonia.themis.central.distribution.KybernetesDistributedTestSupport
                .createTlsMaterial(tlsDirectory);
        var skew = Duration.ofMillis(50);
        var lifetime = Duration.ofSeconds(15);
        var id = UUID.randomUUID();
        var when = CLOCK.instant();
        var origin = new net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference(
                "Harmonia", net.fhirfactory.harmonia.model.core.naming.Topic.fromCanonicalNameWithVersion(
                        "Domain=Health.Owner=Harmonia.Service:000\\.001=Themis"), UUID.randomUUID());
        var report = new ThemisIntegrityReport(id, origin, THEMIS_CENTRAL, "scope-a",
                "THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE", UUID.randomUUID(), when, when.plus(lifetime));
        var scope = new ThemisIntegrityReceiver.Scope("Harmonia", "scope-a", Set.of(THEMIS_CENTRAL),
                Map.of(keycloak.user.identityId(),new AgentProvisioning(THEMIS_CENTRAL, Set.of(origin),
                        Set.of("report"))), skew, lifetime);
        var receiver = new ThemisIntegrityReceiver(scope,centralPep,themisSink,CLOCK);
        var foreign = new HashMap<>(report.fields());
        foreign.put("deployment","scope-b");
        assertThrows(SecurityException.class, () -> receiver.receive(credential,ThemisIntegrityReport.decode(foreign)));
        var dropped = new java.util.concurrent.atomic.AtomicBoolean();
        var host = new ThemisIntegritySender.Host() {
            /** The controlled probe has exactly one original identity. */
            public ThemisIntegrityReport retain(UUID occurrence, String reason) {
                assertFalse(dropped.get());
                assertEquals(id, occurrence);
                return report;
            }
            /** Authorise the service independently of an operator credential. */
            public SignedPassport reporter(ThemisIntegrityReport original) { return credential; }
            /** Drop the first successful response after real database commitment. */
            public long deliver(ThemisIntegrityReport original, SignedPassport passport) throws Exception {
                var receipt = receiver.receive(passport,original);
                if (!dropped.getAndSet(true)) throw new java.io.IOException();
                return original.verify(passport.passport().identityId(),receipt);
            }
            /** Only the original durable outcome may complete recovery. */
            public void escalate(UUID occurrence) { fail("Premature escalation"); }
            /** Only a verified epoch discharges custody. */
            public void handled(ThemisIntegrityReport original,long epoch) {
                assertEquals(report.fields(),original.fields());
                assertTrue(epoch > 0);
            }
        };
        var key = javax.crypto.KeyGenerator.getInstance("AES").generateKey();
        try (var custody = new IntegrityCustody(volume,key)) {
            var port = new ThemisIntegritySender(custody,host,sender,CLOCK,skew,lifetime,net.fhirfactory.harmonia.kleio.core.AuditTiming.supplied(),(signal,reason) -> fail());
            assertThrows(IllegalStateException.class, () -> port.request(id,ControlSignal.HOLD_GLOBAL,report.reason()));
            assertTrue(dropped.get());
            assertEquals(id,port.pendingIntegrityProbe().orElseThrow());
        }
        var state = controls.current();
        assertEquals(net.fhirfactory.harmonia.kybernetes.api.domain.ControlState.HOLD_GLOBAL,state.state());
        try (var custody = new IntegrityCustody(volume,key)) {
            var port = new ThemisIntegritySender(custody,host,sender,CLOCK,skew,lifetime,net.fhirfactory.harmonia.kleio.core.AuditTiming.supplied(),(signal,reason) -> fail());
            assertEquals(id,port.pendingIntegrityProbe().orElseThrow());
            await(port::reconcileIntegrity, "original report after reserved retry delay");
            assertEquals(state,controls.current());
        }
        try (var custody = new IntegrityCustody(volume,key)) {
            assertTrue(custody.outstanding().isEmpty());
            var port = new ThemisIntegritySender(custody, host, sender, CLOCK, skew, lifetime,
                    net.fhirfactory.harmonia.kleio.core.AuditTiming.supplied(), (signal, reason) -> fail());
            port.request(id, ControlSignal.HOLD_GLOBAL, report.reason());
            assertTrue(custody.outstanding().isEmpty());
        }
        net.fhirfactory.harmonia.kybernetes.central.http.IntegrityHttpsChecks.exercise(
                tls, receiver, centralPep, report, credential, operator, state.controlEpoch());
        assertEquals(state, controls.current());
        passports.revoke(credential,keycloak.userEvidence,"OPERATOR_REQUEST");
        await(() -> !centralPep.permits(credential,KybernetesOperation.THEMIS_INTEGRITY_REPORT),"revoked reporter");
        assertThrows(SecurityException.class, () -> receiver.receive(credential,report));
        assertEquals(state,controls.current());
    }
}
