/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import net.fhirfactory.harmonia.themis.api.identity.IdentityEvidenceVerifier;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.api.repository.PolicyRepositoryManagement;
import net.fhirfactory.harmonia.themis.central.audit.MandatoryAuditCapture;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.CentralAuthorityStateSnapshot;
import net.fhirfactory.harmonia.themis.central.distribution.JdbcCentralAuthoritySnapshotReader;
import net.fhirfactory.harmonia.themis.central.distribution.PolicyBasedSatelliteControlAuthorizer;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.eligibility.JdbcIdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.management.CentralManagementEndpoint;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.passport.PassportService;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.central.repository.PolicyBasedRepositoryOperationAuthorizer;
import net.fhirfactory.harmonia.themis.central.repository.PolicyRepositoryManagementService;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.management.CentralManagementMessageCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportSigner;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertionVerifier;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;

/** Test-only binding of the existing Central contracts, policy catalogue and status endpoint. */
final class ThemisCentralManagementTestSupport {
    private ThemisCentralManagementTestSupport() {
    }

    static Management create(ThemisCentralSatelliteSupport.DataSourceFixture fixture,
                             IdentityEvidenceVerifier identityVerifier,
                             CentralOperationalGate gateA, CentralOperationalGate gateB) {
        return create(fixture, identityVerifier, gateA, gateB, occurrence -> true);
    }

    static Management create(ThemisCentralSatelliteSupport.DataSourceFixture fixture,
                             IdentityEvidenceVerifier identityVerifier,
                             CentralOperationalGate gateA, CentralOperationalGate gateB,
                             MandatoryAuditCapture auditCapture) {
        Clock clock = Clock.systemUTC();
        PassportVerifier passportVerifier = new PassportVerifier(() -> fixture.trustAnchors,
                fixture.passportCodec, fixture.signatures, fixture.ledger, clock);
        PassportAuthority passports = new PassportService(identityVerifier, fixture.eligibility, fixture.store,
                fixture.repositoryCodec, fixture.validator, fixture.ledger,
                new PassportSigner(fixture.keys.getPrivate(), "central-live-key", fixture.passportCodec,
                        fixture.signatures), passportVerifier, occurrence -> true,
                (signal, reason) -> { }, clock, Duration.ofHours(2));

        InfrastructureOperationCatalogue catalogue = new InfrastructureOperationCatalogue(
                new AuthorisationDictionaryGenerator(new CanonicalJsonCodec(), fixture.repositoryCodec,
                        fixture.validator));
        CentralOperationPolicy operationsA = new CentralOperationPolicy(catalogue, fixture.validator, clock,
                "central-a", Set.of(ThemisCentralSatelliteSupport.SATELLITE_ID));
        CentralOperationPolicy operationsB = new CentralOperationPolicy(catalogue, fixture.validator, clock,
                "central-b", Set.of(ThemisCentralSatelliteSupport.SATELLITE_ID));
        PolicyRepositoryManagement managementA = new PolicyRepositoryManagementService(fixture.store,
                fixture.repositoryCodec, fixture.validator, passportVerifier,
                new PolicyBasedRepositoryOperationAuthorizer(operationsA.adjudicator(), operationsA),
                fixture.snapshotSigner, auditCapture, (signal, reason) -> { });
        PolicyRepositoryManagement managementB = new PolicyRepositoryManagementService(fixture.store,
                fixture.repositoryCodec, fixture.validator, passportVerifier,
                new PolicyBasedRepositoryOperationAuthorizer(operationsB.adjudicator(), operationsB),
                fixture.snapshotSigner, auditCapture, (signal, reason) -> { });
        IdentityRoleAssignmentService assignmentsA = new IdentityRoleAssignmentService(fixture.eligibility,
                fixture.store, fixture.repositoryCodec, fixture.validator, passportVerifier,
                new PolicyBasedRepositoryOperationAuthorizer(operationsA.adjudicator(), operationsA),
                occurrence -> true, (signal, reason) -> { }, clock, gateA);
        IdentityRoleAssignmentService assignmentsB = new IdentityRoleAssignmentService(fixture.eligibility,
                fixture.store, fixture.repositoryCodec, fixture.validator, passportVerifier,
                new PolicyBasedRepositoryOperationAuthorizer(operationsB.adjudicator(), operationsB),
                occurrence -> true, (signal, reason) -> { }, clock, gateB);
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        CentralManagementMessageCodec codec = new CentralManagementMessageCodec(json, fixture.repositoryCodec,
                fixture.passportCodec);
        TrustAnchors deploymentTrust = new TrustAnchors(Map.of("deployment-test", fixture.keys.getPublic()));
        DeploymentIdentityAssertionVerifier deploymentVerifier = new DeploymentIdentityAssertionVerifier(
                () -> deploymentTrust, Set.of("oidc:" + "a".repeat(64)), json, fixture.signatures, clock,
                Duration.ofMinutes(2), Duration.ofSeconds(15));
        CentralManagementEndpoint endpointA = new CentralManagementEndpoint("central-a", codec, managementA,
                passports, assignmentsA, gateA, passportVerifier, fixture.store, fixture.repositoryCodec,
                operationsA, deploymentVerifier);
        CentralManagementEndpoint endpointB = new CentralManagementEndpoint("central-b", codec, managementB,
                passports, assignmentsB, gateB, passportVerifier, fixture.store, fixture.repositoryCodec,
                operationsB, deploymentVerifier);
        return new Management(endpointA, endpointB, codec);
    }

    static GroupedAuthorisationDecision repositoryLoadDecision(
            net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent content,
            net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision revision,
            String selectedRoleId, CanonicalJsonCodec json, PolicyRepositoryCodec repositoryCodec,
            PolicyValidator validator) {
        InfrastructureOperationCatalogue catalogue = new InfrastructureOperationCatalogue(
                new AuthorisationDictionaryGenerator(json, repositoryCodec, validator));
        CentralOperationPolicy policy = new CentralOperationPolicy(catalogue, validator, Clock.systemUTC(),
                "central-fresh", Set.of("satellite-bootstrap"));
        return policy.adjudicator().adjudicate(content, revision, selectedRoleId,
                policy.centralRequest("repositoryPolicyLoad"));
    }

    record Management(CentralManagementEndpoint first, CentralManagementEndpoint second,
                      CentralManagementMessageCodec codec) {
    }
}