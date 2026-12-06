/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.repository.factory;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import org.junit.jupiter.api.Test;

import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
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
}