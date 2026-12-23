/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.identity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.passport.PassportLedgerException;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/** Synthetic clinical Role fixture construction for live Passport and Central policy tests. */
final class KeycloakLiveTestSupport {
    private KeycloakLiveTestSupport() {
    }



    static PolicyRepositoryContent withPatientWriterRole(PolicyRepositoryContent base) {
        Topic patientConcept = AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        Topic changeFunction = AuthorisationDictionary.CHANGE_FUNCTION;
        Topic confidential = AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT;
        AuthorisationProfileItem writerItem = patientRoleItem(patientConcept, changeFunction, confidential);
        Map<String, NamedPolicy> policies = new HashMap<>(base.policies());
        policies.put("policy.patient-writer", new NamedPolicy("policy.patient-writer", "Patient change"));
        Map<String, AuthorisationProfileItem> items = new HashMap<>(base.profileItems());
        items.put(writerItem.id(), writerItem);
        Map<String, AuthorisationProfile> profiles = new HashMap<>(base.profiles());
        profiles.put("profile.patient-writer", new AuthorisationProfile("profile.patient-writer", "Patient writer",
                List.of(writerItem.id()), List.of()));
        Map<String, Role> roles = new HashMap<>(base.roles());
        roles.put("role.patient-writer", new Role("role.patient-writer", "Patient writer Role",
                List.of(), List.of("profile.patient-writer")));
        return new PolicyRepositoryContent(base.softwareRelease(), policies, items, profiles, roles);
    }

    private static AuthorisationProfileItem patientRoleItem(Topic concept, Topic function, Topic securityRequirement) {
        AuthorisationConcern concern = new AuthorisationConcern(
                List.of(TopicMask.fromCanonicalExpression(concept.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(function.getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal(),
                List.of(TopicMask.fromCanonicalExpression(securityRequirement.getCanonicalNameWithVersion(), false)));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(
                List.of(TopicMask.fromCanonicalExpression(concept.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(function.getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal());
        return new AuthorisationProfileItem("item.patient-writer", "Patient writer", List.of(concern),
                List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
    }

    static void assertSelectedRoleDoesNotBorrowOtherEligibleRole(SignedPassport writerPassport,
                                                                  JdbcPolicyRepositoryStore repositoryStore,
                                                                  PolicyRepositoryCodec repositoryCodec,
                                                                  PolicyValidator validator) {
        var stored = repositoryStore.current().orElseThrow();
        var content = repositoryCodec.decode(stored.canonicalContent());
        Topic patientConcept = AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        Topic accessFunction = AuthorisationDictionary.ACCESS_FUNCTION;
        Topic confidential = AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT;
        InformationUnitReference iu = new InformationUnitReference(patientConcept,
                java.util.UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e"), 7);
        Instant now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        AuthorisationRequest request = AuthorisationDictionary.patientInformationAccess(java.util.UUID.randomUUID(), iu,
                java.util.List.of(confidential), now, "live-host");
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        registry.register(new AuthorisationContext("patient.access.check", patientConcept, accessFunction));
        var contextFacts = new RegisteredRequestContextFactsProvider(registry,
                (contextId, item) -> new RequestContextFacts(FactsStatus.VERIFIED, patientConcept, accessFunction,
                        item.associatedInstant(), item.associatedLocation()));
        var requestFacts = new RequestValidator(reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, iu, java.util.List.of(confidential)), contextFacts);
        var adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                requestFacts, new CompleteItemAdjudicator(), Clock.systemUTC());

        org.junit.jupiter.api.Assertions.assertEquals("role.patient-writer", writerPassport.passport().selectedRoleId());
        org.junit.jupiter.api.Assertions.assertEquals(net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome.PERMIT,
                adjudicator.adjudicate(content, stored.revision(), "role.patient-reader", request).outcome());
        org.junit.jupiter.api.Assertions.assertEquals(net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome.DENY,
                adjudicator.adjudicate(content, stored.revision(), writerPassport.passport().selectedRoleId(), request)
                        .outcome());
    }

    static void exerciseRenewalVectors(IdentityEvidenceVerifier identityVerifier,
                                       JdbcIdentityRoleEligibility eligibility,
                                       JdbcPolicyRepositoryStore repositoryStore,
                                       PolicyRepositoryCodec repositoryCodec,
                                       PolicyValidator policyValidator,
                                       JdbcPassportLedger ledger,
                                       PassportSigner signer,
                                       PassportVerifier currentVerifier,
                                       PassportCodec passportCodec,
                                       TrustAnchors trustAnchors,
                                       Ed25519SignatureService signatures,
                                       IdentityRoleAssignmentService roleAssignments,
                                       DataSource dataSource,
                                       String userEvidence, String administratorEvidence, String identityId)
            throws Exception {
        MandatoryAuditCapture audit = occurrence -> true;
        ControlSignalSink controls = (signal, reason) -> { };
        PassportService service = new PassportService(identityVerifier, eligibility, repositoryStore, repositoryCodec,
                policyValidator, ledger, signer, currentVerifier, audit, controls, Clock.systemUTC(),
                java.time.Duration.ofHours(2));

        SignedPassport wrongIdentityCandidate = service.issue(userEvidence, "role.patient-reader",
                java.time.Duration.ofMinutes(10));
        assertRejectedRenewalWithoutLedgerMutation(service, wrongIdentityCandidate, administratorEvidence, dataSource);

        MutableClock boundaryClock = new MutableClock(Instant.now());
        PassportVerifier boundaryVerifier = new PassportVerifier(() -> trustAnchors, passportCodec, signatures,
                ledger, boundaryClock);
        PassportService boundaryService = new PassportService(identityVerifier, eligibility, repositoryStore,
                repositoryCodec, policyValidator, ledger, signer, boundaryVerifier, audit, controls, boundaryClock,
                java.time.Duration.ofHours(2));
        SignedPassport expiring = boundaryService.issue(userEvidence, "role.patient-reader",
                java.time.Duration.ofSeconds(30));
        boundaryClock.set(expiring.passport().expiresAt().minusNanos(1));
        SignedPassport renewedAtBoundary = boundaryService.renew(expiring, userEvidence,
                java.time.Duration.ofMinutes(1));
        org.junit.jupiter.api.Assertions.assertTrue(boundaryVerifier.verify(renewedAtBoundary).valid());
        boundaryClock.set(renewedAtBoundary.passport().expiresAt());
        assertRejectedRenewalWithoutLedgerMutation(boundaryService, renewedAtBoundary, userEvidence, dataSource);


        SignedPassport administrator = service.issue(administratorEvidence, "role.themis-administrator",
                java.time.Duration.ofMinutes(10));
        SignedPassport withdrawnCandidate = service.issue(userEvidence, "role.patient-reader",
                java.time.Duration.ofMinutes(10));
        roleAssignments.withdraw(administrator, identityId, "role.patient-reader", "PASS_0004_WITHDRAWN_ELIGIBILITY");
        assertRejectedRenewalWithoutLedgerMutation(service, withdrawnCandidate, userEvidence, dataSource);
        SignedPassport restorationAdministrator = service.issue(administratorEvidence, "role.themis-administrator",
                java.time.Duration.ofMinutes(10));
        roleAssignments.grant(restorationAdministrator, identityId, "role.patient-reader");
    }

    static SignedPassport exerciseLifecycleConcurrencyVectors(PassportService service,
                                                              IdentityRoleAssignmentService roleAssignments,
                                                              PassportVerifier verifier, JdbcPassportLedger ledger,
                                                              DataSource dataSource,
                                                              String userEvidence, String administratorEvidence,
                                                              String targetIdentityId) throws Exception {
        SignedPassport predecessor = service.issue(userEvidence, "role.patient-reader",
                java.time.Duration.ofMinutes(10));
        long countBeforeRace = passportCount(dataSource);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<Boolean> first = workers.submit(() -> renewOnce(service, predecessor, userEvidence, start));
            Future<Boolean> second = workers.submit(() -> renewOnce(service, predecessor, userEvidence, start));
            start.countDown();
            int successful = (first.get(20, TimeUnit.SECONDS) ? 1 : 0)
                    + (second.get(20, TimeUnit.SECONDS) ? 1 : 0);
            org.junit.jupiter.api.Assertions.assertEquals(1, successful);
            org.junit.jupiter.api.Assertions.assertEquals(countBeforeRace + 1, passportCount(dataSource));
            var raceCurrency = ledger.currentCurrencySnapshot();
            org.junit.jupiter.api.Assertions.assertTrue(
                    raceCurrency.revokedPassportIds().contains(predecessor.passport().passportId()));
        } finally {
            start.countDown();
            workers.shutdownNow();
            org.junit.jupiter.api.Assertions.assertTrue(workers.awaitTermination(10, TimeUnit.SECONDS));
        }

        SignedPassport renewalFirst = service.issue(userEvidence, "role.patient-reader", java.time.Duration.ofMinutes(10));
        ExecutorService renewalFirstWorkers = Executors.newFixedThreadPool(2);
        CountDownLatch renewalFirstStart = new CountDownLatch(1);
        CountDownLatch renewalFirstComplete = new CountDownLatch(1);
        SignedPassport firstReplacement;
        try {
            Future<SignedPassport> renewal = renewalFirstWorkers.submit(() -> {
                renewalFirstStart.await();
                try {
                    return service.renew(renewalFirst, userEvidence, java.time.Duration.ofMinutes(10));
                } finally {
                    renewalFirstComplete.countDown();
                }
            });
            Future<Long> withdrawal = renewalFirstWorkers.submit(() -> {
                renewalFirstStart.await();
                if (!renewalFirstComplete.await(20, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("renewal-first ordering was not established");
                }
                SignedPassport manager = service.issue(administratorEvidence, "role.themis-administrator",
                        java.time.Duration.ofMinutes(10));
                return roleAssignments.withdraw(manager, targetIdentityId, "role.patient-reader",
                        "PASS_0007_RENEWAL_FIRST");
            });
            renewalFirstStart.countDown();
            firstReplacement = renewal.get(25, TimeUnit.SECONDS);
            withdrawal.get(25, TimeUnit.SECONDS);
        } finally {
            renewalFirstStart.countDown();
            renewalFirstWorkers.shutdownNow();
            org.junit.jupiter.api.Assertions.assertTrue(renewalFirstWorkers.awaitTermination(10, TimeUnit.SECONDS));
        }
        org.junit.jupiter.api.Assertions.assertFalse(verifier.verify(firstReplacement).valid());

        SignedPassport grantAdministrator = service.issue(administratorEvidence, "role.themis-administrator",
                java.time.Duration.ofMinutes(10));
        roleAssignments.grant(grantAdministrator, targetIdentityId, "role.patient-reader");
        SignedPassport withdrawalFirst = service.issue(userEvidence, "role.patient-reader",
                java.time.Duration.ofMinutes(10));
        ExecutorService withdrawalFirstWorkers = Executors.newFixedThreadPool(2);
        CountDownLatch withdrawalFirstStart = new CountDownLatch(1);
        CountDownLatch withdrawalFirstComplete = new CountDownLatch(1);
        try {
            Future<Long> withdrawal = withdrawalFirstWorkers.submit(() -> {
                withdrawalFirstStart.await();
                SignedPassport manager = service.issue(administratorEvidence, "role.themis-administrator",
                        java.time.Duration.ofMinutes(10));
                try {
                    return roleAssignments.withdraw(manager, targetIdentityId, "role.patient-reader",
                            "PASS_0007_WITHDRAWAL_FIRST");
                } finally {
                    withdrawalFirstComplete.countDown();
                }
            });
            Future<RenewalAttempt> renewal = withdrawalFirstWorkers.submit(() -> {
                withdrawalFirstStart.await();
                if (!withdrawalFirstComplete.await(20, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("withdrawal-first ordering was not established");
                }
                long countBefore = passportCount(dataSource);
                boolean renewed;
                try {
                    service.renew(withdrawalFirst, userEvidence, java.time.Duration.ofMinutes(10));
                    renewed = true;
                } catch (CentralAccessDeniedException | PassportLedgerException denied) {
                    renewed = false;
                }
                return new RenewalAttempt(renewed, countBefore, passportCount(dataSource));
            });
            withdrawalFirstStart.countDown();
            withdrawal.get(25, TimeUnit.SECONDS);
            RenewalAttempt attempt = renewal.get(25, TimeUnit.SECONDS);
            org.junit.jupiter.api.Assertions.assertFalse(attempt.renewed());
            org.junit.jupiter.api.Assertions.assertEquals(attempt.countBefore(), attempt.countAfter());
        } finally {
            withdrawalFirstStart.countDown();
            withdrawalFirstWorkers.shutdownNow();
            org.junit.jupiter.api.Assertions.assertTrue(withdrawalFirstWorkers.awaitTermination(10, TimeUnit.SECONDS));
        }

        SignedPassport restoreAdministrator = service.issue(administratorEvidence, "role.themis-administrator",
                java.time.Duration.ofMinutes(10));
        roleAssignments.grant(restoreAdministrator, targetIdentityId, "role.patient-reader");

        SignedPassport revocationCandidate = service.issue(administratorEvidence, "role.themis-administrator",
                java.time.Duration.ofMinutes(10));
        long sequenceBeforeRevoke = ledger.currentCurrencySnapshot().revocationSequence();
        service.revoke(revocationCandidate, administratorEvidence, "PASS_0007_REPEAT_REVOKE");
        var afterFirstRevoke = ledger.currentCurrencySnapshot();
        long sequenceAfterFirstRevoke = afterFirstRevoke.revocationSequence();
        org.junit.jupiter.api.Assertions.assertEquals(sequenceBeforeRevoke + 1, sequenceAfterFirstRevoke);
        org.junit.jupiter.api.Assertions.assertTrue(
                afterFirstRevoke.revokedPassportIds().contains(revocationCandidate.passport().passportId()));
        service.revoke(revocationCandidate, administratorEvidence, "PASS_0007_REPEAT_REVOKE");
        var afterRepeatedRevoke = ledger.currentCurrencySnapshot();
        org.junit.jupiter.api.Assertions.assertEquals(sequenceAfterFirstRevoke,
                afterRepeatedRevoke.revocationSequence());
        org.junit.jupiter.api.Assertions.assertTrue(
                afterRepeatedRevoke.revokedPassportIds().contains(revocationCandidate.passport().passportId()));
        return service.issue(userEvidence, "role.patient-reader", java.time.Duration.ofMinutes(10));
    }

    private static boolean renewOnce(PassportService service, SignedPassport predecessor, String evidence,
                                     CountDownLatch start) throws InterruptedException {
        start.await();
        try {
            service.renew(predecessor, evidence, java.time.Duration.ofMinutes(10));
            return true;
        } catch (CentralAccessDeniedException | PassportLedgerException expectedConcurrentRejection) {
            return false;
        }
    }

    private record RenewalAttempt(boolean renewed, long countBefore, long countAfter) {
    }


    static void assertRejectedRenewalWithoutLedgerMutation(PassportService service, SignedPassport current,
                                                           String identityEvidence, DataSource dataSource)
            throws Exception {
        long countBefore = passportCount(dataSource);
        org.junit.jupiter.api.Assertions.assertThrows(CentralAccessDeniedException.class,
                () -> service.renew(current, identityEvidence, java.time.Duration.ofMinutes(10)));
        org.junit.jupiter.api.Assertions.assertEquals(countBefore, passportCount(dataSource));
    }

    private static long passportCount(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT count(*) FROM themis_passport");
             var rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new IllegalStateException("Passport ledger count query returned no result");
            }
            return rows.getLong(1);
        }
    }

    static final class MutableClock extends Clock {
        private final AtomicReference<Instant> instant;
        private final ZoneId zone;

        MutableClock(Instant initial) {
            this(initial, ZoneOffset.UTC);
        }

        private MutableClock(Instant initial, ZoneId zone) {
            this.instant = new AtomicReference<>(initial);
            this.zone = zone;
        }

        void set(Instant value) {
            instant.set(value);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new MutableClock(instant(), zone);
        }

        @Override
        public Instant instant() {
            return instant.get();
        }
    }
}