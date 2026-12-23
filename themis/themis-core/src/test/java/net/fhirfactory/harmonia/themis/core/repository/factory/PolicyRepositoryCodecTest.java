/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.repository.factory;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import org.junit.jupiter.api.Test;
/** Checks deterministic repository interchange and rejection of noncanonical JSON. */
class PolicyRepositoryCodecTest {
    private final PolicyRepositoryCodec codec = new PolicyRepositoryCodec(new CanonicalJsonCodec());

    @Test
    void repositoryContentRoundTripsWithStableCanonicalBytes() {
        PolicyRepositoryContent content = content();

        byte[] first = codec.encode(content);
        PolicyRepositoryContent decoded = codec.decode(first);

        assertArrayEquals(first, codec.encode(decoded));
        assertEquals(64, codec.sha256(content).length());
        assertEquals(codec.sha256(content), codec.sha256(decoded));
        assertTrue(new String(first, StandardCharsets.UTF_8).contains("\"roles\""));
        org.junit.jupiter.api.Assertions.assertFalse(
                new String(first, StandardCharsets.UTF_8).contains("roleRetrievalScopes"));
    }

    @Test
    void scopeLessHeadEraRepositorySchemaDecodesWithoutChangingCanonicalBytesOrDigest() throws Exception {
        byte[] predecessorBytes = new CanonicalJsonCodec().encode(Map.of(
                "softwareRelease", "software-0.0.0",
                "policies", Map.of(),
                "profileItems", Map.of(),
                "profiles", Map.of(),
                "roles", Map.of()));

        PolicyRepositoryContent decodedPredecessor = codec.decode(predecessorBytes);
        String predecessorDigest = java.util.HexFormat.of().formatHex(
                java.security.MessageDigest.getInstance("SHA-256").digest(predecessorBytes));

        assertTrue(decodedPredecessor.roleRetrievalScopes().isEmpty());
        assertArrayEquals(predecessorBytes, codec.encode(decodedPredecessor));
        assertEquals(predecessorDigest, codec.sha256(decodedPredecessor));
    }

    @Test
    void scopedRepositoryRoundTripsAndKeepsScopeOrderingDeterministic() {
        UUID second = UUID.fromString("223e4567-e89b-42d3-a456-426614174000");
        UUID first = UUID.fromString("123e4567-e89b-42d3-a456-426614174000");
        RoleRetrievalScope scope = new RoleRetrievalScope(Set.of(second, first),
                Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2027-01-01T00:00:00Z"));
        PolicyRepositoryContent content = withScope(scope);

        byte[] encoded = codec.encode(content);
        PolicyRepositoryContent decoded = codec.decode(encoded);

        assertEquals(content.roleRetrievalScopes(), decoded.roleRetrievalScopes());
        assertArrayEquals(encoded, codec.encode(decoded));
        assertTrue(new String(encoded, StandardCharsets.UTF_8)
                .contains("[\"123e4567-e89b-42d3-a456-426614174000\",\"223e4567-e89b-42d3-a456-426614174000\"]"));
    }

    @Test
    void scopedRepositoryRejectsPresentEmptySectionAndUnknownFields() {
        Map<String, Object> legacy = new LinkedHashMap<>();
        legacy.put("softwareRelease", "software-0.0.0");
        legacy.put("policies", Map.of());
        legacy.put("profileItems", Map.of());
        legacy.put("profiles", Map.of());
        legacy.put("roles", Map.of());
        Map<String, Object> emptySection = new LinkedHashMap<>(legacy);
        emptySection.put("roleRetrievalScopes", Map.of());
        assertThrows(IllegalArgumentException.class, () -> codec.decode(new CanonicalJsonCodec().encode(emptySection)));

        Map<String, Object> unknownRootField = new LinkedHashMap<>(legacy);
        unknownRootField.put("unexpected", true);
        assertThrows(IllegalArgumentException.class,
                () -> codec.decode(new CanonicalJsonCodec().encode(unknownRootField)));

        Map<String, Object> invalidScope = new LinkedHashMap<>();
        invalidScope.put("originatingNodeIds", List.of("123e4567-e89b-42d3-a456-426614174000"));
        invalidScope.put("fromInclusive", "2026-01-01T00:00:00Z");
        invalidScope.put("toExclusive", "2027-01-01T00:00:00Z");
        invalidScope.put("extra", "rejected");
        Map<String, Object> scoped = new LinkedHashMap<>(legacy);
        scoped.put("roleRetrievalScopes", Map.of("role", invalidScope));
        assertThrows(IllegalArgumentException.class, () -> codec.decode(new CanonicalJsonCodec().encode(scoped)));
    }

    @Test
    void scopedRepositoryRejectsNonCanonicalOrUnsortedNodeIds() {
        Map<String, Object> scope = Map.of(
                "originatingNodeIds", List.of("223e4567-e89b-42d3-a456-426614174000",
                        "123e4567-e89b-42d3-a456-426614174000"),
                "fromInclusive", "2026-01-01T00:00:00Z",
                "toExclusive", "2027-01-01T00:00:00Z");
        Map<String, Object> legacy = new LinkedHashMap<>();
        legacy.put("softwareRelease", "software-0.0.0");
        legacy.put("policies", Map.of());
        legacy.put("profileItems", Map.of());
        legacy.put("profiles", Map.of());
        legacy.put("roles", Map.of());
        legacy.put("roleRetrievalScopes", Map.of("role", scope));
        assertThrows(IllegalArgumentException.class, () -> codec.decode(new CanonicalJsonCodec().encode(legacy)));
    }

    @Test
    void canonicalJsonRejectsWhitespaceDuplicateKeysAndInvalidUtf8() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();

        assertThrows(IllegalArgumentException.class,
                () -> json.decodeCanonical("{ \"a\":1}".getBytes(StandardCharsets.UTF_8)));
        assertThrows(IllegalArgumentException.class,
                () -> json.decodeCanonical("{\"a\":1,\"a\":2}".getBytes(StandardCharsets.UTF_8)));
        assertThrows(IllegalArgumentException.class, () -> json.decodeCanonical(new byte[]{(byte) 0xc3, 0x28}));
    }

    @Test
    void numericExpansionIsBoundedBeforeLargePlainStringAllocation() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        byte[] exponent = "1e999999999".getBytes(StandardCharsets.UTF_8);

        assertThrows(IllegalArgumentException.class, () -> json.decodeCanonical(exponent));
    }

    private static PolicyRepositoryContent content() {
        AuthorisationConcern concern = new AuthorisationConcern(List.of(TopicMask.all()), List.of(TopicMask.all()),
                TemporalBoundary.universal(), LocationBoundary.constrained("retained-uninterpreted"),
                List.of(TopicMask.fromCanonicalExpression("Security:2=Confidential", false)));
        AuthorisationPrivilege privilege = new AuthorisationPrivilege(List.of(TopicMask.all()),
                List.of(TopicMask.fromCanonicalExpression("Function=ACCESS", false)),
                TemporalBoundary.universal(), LocationBoundary.universal());
        AuthorisationProfileItem item = new AuthorisationProfileItem("item", "Item", List.of(concern),
                List.of(privilege), AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING);
        return new PolicyRepositoryContent("software-0.0.0",
                Map.of("policy", new NamedPolicy("policy", "Policy")), Map.of("item", item),
                Map.of("profile", new AuthorisationProfile("profile", "Profile", List.of("item"), List.of())),
                Map.of("role", new Role("role", "Role", List.of(), List.of("profile"))));
    }

    private static PolicyRepositoryContent withScope(RoleRetrievalScope scope) {
        PolicyRepositoryContent base = content();
        return new PolicyRepositoryContent(base.softwareRelease(), base.policies(), base.profileItems(),
                base.profiles(), base.roles(), Map.of("role", scope));
    }
}