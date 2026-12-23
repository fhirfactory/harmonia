/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.central.access.CentralAccessDeniedException;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.valuesets.ControlSignal;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.passport.JdbcPassportLedger;
import net.fhirfactory.harmonia.themis.central.passport.PassportAuditUnconfirmedException;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryManagementService;
import net.fhirfactory.harmonia.themis.central.repository.RepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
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
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
import net.fhirfactory.harmonia.themis.core.snapshot.SnapshotSigner;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

/** Small test-only policy/key fixtures shared by the PostgreSQL HA integration scenarios. */
final class PostgresHaTestSupport {
    private PostgresHaTestSupport() {
    }

    static PolicyRepositoryContent bootstrapPolicy() {
        List<TopicMask> bootstrapFunction = List.of(
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_LOAD", false),
                TopicMask.fromCanonicalExpression("Function=BOOTSTRAP_ROLE_GRANT", false));
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), bootstrapFunction,
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()), bootstrapFunction,
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("bootstrap.item", "Initial repository load",
                List.of(concern), List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                Map.of("bootstrap.policy", new NamedPolicy("bootstrap.policy", "Restricted bootstrap")),
                Map.of(item.id(), item),
                Map.of("bootstrap.profile", new AuthorisationProfile("bootstrap.profile", "Bootstrap",
                        List.of(item.id()), List.of())),
                Map.of("bootstrap-role", new Role("bootstrap-role", "Bootstrap Role",
                        List.of(), List.of("bootstrap.profile"))));
    }

    static KeyMaterial createKeys() throws Exception {
        return new KeyMaterial(java.security.KeyPairGenerator.getInstance("Ed25519").generateKeyPair());
    }

    static PolicyRepositoryContent repositoryContent(String policyName) {
        List<TopicMask> managementFunctions = List.of(
                TopicMask.fromCanonicalExpression(AuthorisationDictionary.ACCESS_FUNCTION
                        .getCanonicalNameWithVersion(), false),
                TopicMask.fromCanonicalExpression(AuthorisationDictionary.CHANGE_FUNCTION
                        .getCanonicalNameWithVersion(), false));
        AuthorisationConcern managerConcern = new AuthorisationConcern(List.of(TopicMask.all()), managementFunctions,
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege managerPrivilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                managementFunctions, TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem managerItem = new AuthorisationProfileItem("manager.item", "Repository management",
                List.of(managerConcern), List.of(managerPrivilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);

        Topic patientConcept = Topic.fromCanonicalNameWithVersion("System:1=Harmonia.Resource:1=Patient");
        Topic accessFunction = Topic.fromCanonicalName("Function=ACCESS");
        AuthorisationConcern operatorConcern = new AuthorisationConcern(
                List.of(TopicMask.fromCanonicalExpression(patientConcept.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(accessFunction.getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal(), List.of(TopicMask.all()));
        AuthorisationPrivilege operatorPrivilege = new AuthorisationPrivilege(
                List.of(TopicMask.fromCanonicalExpression(patientConcept.getCanonicalNameWithVersion(), false)),
                List.of(TopicMask.fromCanonicalExpression(accessFunction.getCanonicalNameWithVersion(), false)),
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem operatorItem = new AuthorisationProfileItem("operator.item", "Patient read only",
                List.of(operatorConcern), List.of(operatorPrivilege),
                AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                Map.of("manager.policy", new NamedPolicy("manager.policy", policyName),
                        "operator.policy", new NamedPolicy("operator.policy", "Patient read-only operator")),
                Map.of(managerItem.id(), managerItem, operatorItem.id(), operatorItem),
                Map.of("manager.profile", new AuthorisationProfile("manager.profile", "Manager",
                                List.of(managerItem.id()), List.of()),
                        "operator.profile", new AuthorisationProfile("operator.profile", "Patient reader",
                                List.of(operatorItem.id()), List.of())),
                Map.of("manager", new Role("manager", "Manager Role", List.of(), List.of("manager.profile")),
                        "operator", new Role("operator", "Patient read-only Role", List.of(),
                                List.of("operator.profile"))));
    }

    static void verifyAuditBoundaries(DataSource dataSource, JdbcPolicyRepositoryStore store,
                                      PolicyRepositoryCodec codec, PolicyValidator validator,
                                      PassportVerifier passportVerifier, SnapshotSigner snapshotSigner,
                                      IdentityRoleEligibility roleEligibility, JdbcPassportLedger ledger,
                                      PassportSigner passportSigner, IdentityEvidenceVerifier identityVerifier,
                                      RepositoryOperationAuthorizer operationAuthorizer,
                                      SignedPassport currentManager, Clock clock) {
        long currentRevision = store.current().orElseThrow().revision().number();
        PolicyRepositoryManagementService auditBeforeMutation = new PolicyRepositoryManagementService(store,
                codec, validator, passportVerifier, operationAuthorizer, snapshotSigner, occurrence -> false,
                (signal, reason) -> { });
        assertThrows(CentralAccessDeniedException.class, () -> auditBeforeMutation.load(
                repositoryContent("audit-before-mutation-denied"), UUID.randomUUID(), currentRevision, currentManager));
        assertEquals(currentRevision, store.current().orElseThrow().revision().number());

        AtomicInteger auditAttempts = new AtomicInteger();
        PassportService auditAfterMutation = new PassportService(identityVerifier, roleEligibility, store, codec,
                validator, ledger, passportSigner, passportVerifier, occurrence -> auditAttempts.incrementAndGet() == 1,
                (signal, reason) -> { }, clock, Duration.ofHours(1));
        PassportAuditUnconfirmedException unresolved = assertThrows(PassportAuditUnconfirmedException.class,
                () -> auditAfterMutation.issue("live-manager", "manager", Duration.ofMinutes(10)));
        assertEquals(2, auditAttempts.get());
        assertTrue(ledger.currentCurrencySnapshot().revokedPassportIds().contains(unresolved.passportId()));
        assertEquals(currentRevision, store.current().orElseThrow().revision().number());
    }

    record KeyMaterial(java.security.KeyPair pair) {
        java.security.PrivateKey privateKey() {
            return pair.getPrivate();
        }

        java.security.PublicKey publicKey() {
            return pair.getPublic();
        }
    }
}