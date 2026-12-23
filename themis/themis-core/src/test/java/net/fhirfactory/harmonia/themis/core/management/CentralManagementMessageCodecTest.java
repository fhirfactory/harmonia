/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.management;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.model.core.security.repository.SignedSnapshot;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.management.valuesets.CentralManagementStatus;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.DeploymentIdentityAssertion;
import net.fhirfactory.harmonia.themis.core.signature.SignedDeploymentIdentityAssertion;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies strict canonical round-trips for all management request and response variants. */
class CentralManagementMessageCodecTest {
    /** Every public management operation preserves its exact typed payload and rejects missing protocol framing. */
    @Test
    @DisplayName("THEMIS-CENT-0001 Central management message framing is bounded and typed")
    void managementMessagesRoundTripWithExactTypesAndCanonicalBytes() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(json);
        PassportCodec passportCodec = new PassportCodec(json);
        var generator = new AuthorisationDictionaryGenerator(json, repositoryCodec, new PolicyValidator());
        var content = generator.loadDefaultPolicyRepository();
        byte[] claims = passportCodec.encode(new Passport(UUID.fromString("8e170394-80e8-4700-9ac7-d78390b262df"),
                "oidc:" + "a".repeat(64), "role.themis-administrator",
                Instant.parse("2026-12-07T10:00:00Z"), Instant.parse("2026-12-07T11:00:00Z"), 4));
        SignedPassport signedPassport = new SignedPassport(passportCodec.decode(claims), "test-key", claims,
                new byte[]{1, 2, 3});
        RepositoryRevision revision = new RepositoryRevision(7, repositoryCodec.sha256(content));
        byte[] repositoryBytes = repositoryCodec.encode(content);
        SignedSnapshot snapshot = new SignedSnapshot(revision, "test-key", repositoryBytes, new byte[]{4, 5, 6});
        DeploymentIdentityAssertion assertion = new DeploymentIdentityAssertion("central-a", "oidc:" + "a".repeat(64),
                Instant.parse("2026-12-07T10:00:00Z"), UUID.fromString("657d43fc-063d-4c0a-a62f-1c4f2336bdc2"));
        SignedDeploymentIdentityAssertion signedAssertion = new SignedDeploymentIdentityAssertion("test-key",
                assertion.canonicalBytes(json), new byte[64]);
        UUID requestId = UUID.fromString("5dbb91a2-e6e6-412a-93bb-eaf881a4aa94");
        List<CentralManagementMessage> messages = List.of(
                new CentralManagementMessage.LoadRepository("central-a", requestId, UUID.randomUUID(), 6,
                        content, signedPassport),
                new CentralManagementMessage.ReadSnapshot("central-a", requestId, signedPassport),
                new CentralManagementMessage.IssuePassport("central-a", requestId, "opaque-evidence",
                        "role.themis-operator", 3600),
                new CentralManagementMessage.RenewPassport("central-a", requestId, signedPassport,
                        "opaque-evidence", 3600),
                new CentralManagementMessage.ChangeSelectedRole("central-a", requestId, signedPassport,
                        "opaque-evidence", "role.themis-operator", 3600),
                new CentralManagementMessage.RevokePassport("central-a", requestId, signedPassport,
                        "opaque-evidence", "TEST_REVOCATION"),
                new CentralManagementMessage.AssignRole("central-a", requestId, signedPassport,
                        "oidc:" + "b".repeat(64), "role.themis-operator"),
                new CentralManagementMessage.WithdrawRole("central-a", requestId, signedPassport,
                        "oidc:" + "b".repeat(64), "role.themis-operator", "TEST_WITHDRAWAL"),
                new CentralManagementMessage.Readiness("central-a", requestId, signedPassport),
                new CentralManagementMessage.Readiness("central-a", requestId, signedAssertion),
                new CentralManagementMessage.RevisionResult("central-a", requestId, revision),
                new CentralManagementMessage.SnapshotResult("central-a", requestId, snapshot),
                new CentralManagementMessage.PassportResult("central-a", requestId, signedPassport),
                new CentralManagementMessage.StatusResult("central-a", requestId,
                        new CentralManagementStatusReport(CentralManagementStatus.OPERATIONAL, false,
                                Map.of("authoritativeRepositoryVerified", true,
                                        "processingPermissionConfirmed", true,
                                        "mandatoryAuditCaptureAvailable", true))),
                new CentralManagementMessage.RoleAssignmentResult("central-a", requestId, 5),
                new CentralManagementMessage.CommandResult("central-a", requestId, true),
                new CentralManagementMessage.Failure("central-a", requestId, "AUTHORITY_UNAVAILABLE"));
        CentralManagementMessageCodec codec = new CentralManagementMessageCodec(json, repositoryCodec, passportCodec);

        for (CentralManagementMessage original : messages) {
            byte[] encoded = codec.encode(original);
            assertTrue(CentralManagementMessageCodec.isManagementEnvelope(encoded));
            CentralManagementMessage decoded = codec.decode(encoded);
            assertEquals(original.getClass(), decoded.getClass());
            assertEquals(original.requestId(), decoded.requestId());
            assertArrayEquals(encoded, codec.encode(decoded));
        }

        assertFalse(CentralManagementMessageCodec.isManagementEnvelope(new byte[]{1, 2, 3}));
        assertThrows(IllegalArgumentException.class, () -> codec.decode(new byte[]{1, 2, 3}));
    }
}