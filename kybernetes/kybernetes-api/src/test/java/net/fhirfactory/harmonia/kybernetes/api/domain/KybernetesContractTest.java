/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Component-level checks for the shared Kybernetes state and control contracts. */
class KybernetesContractTest {
    private static final Instant NOW = Instant.parse("2026-12-13T00:00:00Z");

    @Test
    @DisplayName("KYBERNETES-REGISTRY-0001 preserves component incarnation identity")
    void componentIdentityRejectsInvalidIncarnations() {
        ComponentIdentity identity = new ComponentIdentity(reference(), 1);

        assertTrue(identity.reference().id().equals(reference().id()));
        assertThrows(IllegalArgumentException.class, () -> new ComponentIdentity(reference(), 0));
    }

    @Test
    @DisplayName("KYBERNETES-STATUS-0001 rejects stale Current-State authority")
    void snapshotExpiresAtItsAuthorityBoundary() {
        CurrentStateSnapshot snapshot = new CurrentStateSnapshot(1, NOW, NOW.plusSeconds(5), true, List.of());

        assertTrue(snapshot.isCurrentAt(NOW.plusSeconds(4)));
        assertFalse(snapshot.isCurrentAt(NOW.plusSeconds(5)));
        assertFalse(new CurrentStateSnapshot(1, NOW, NOW.plusSeconds(5), false, List.of()).isCurrentAt(NOW));
    }

    @Test
    @DisplayName("KYBERNETES-TARGET-0001.01 rejects incomplete and cyclic declared dependencies")
    void targetRequiresAllDependenciesToBeDeclaredAndAcyclic() {
        ComponentRequirement central = new ComponentRequirement("central", "control", 1, Set.of("database"));

        assertThrows(IllegalArgumentException.class, () -> new OperationalTargetState("target", List.of(central)));
        ComponentRequirement database = new ComponentRequirement("database", "durability", 1, Set.of("central"));
        assertThrows(IllegalArgumentException.class,
                () -> new OperationalTargetState("target", List.of(central, database)));
    }

    @Test
    @DisplayName("KYBERNETES-TARGET-0001.04 permits distinct obligations for one component")
    void targetCanRequireMultipleCapabilitiesFromOneComponent() {
        OperationalTargetState target = new OperationalTargetState("target", List.of(
                new ComponentRequirement("gateway-admission", "gateway", "admission", 1, Set.of()),
                new ComponentRequirement("gateway-durability", "gateway", "durability", 1,
                        Set.of("gateway-admission"))));

        assertTrue(target.requirements().stream().allMatch(requirement -> requirement.componentId().equals("gateway")));
        assertEquals(2, target.requirements().size());
    }

    @Test
    @DisplayName("KYBERNETES-PERMISSION-0001 requires exact target and control epochs")
    void permissionGrantExpiresAndRejectsStaleEpochs() {
        PermissionGrant grant = new PermissionGrant(UUID.randomUUID(), new ComponentIdentity(reference(), 2),
                PermissionScope.NORMAL, 4, 8, NOW, NOW.plusSeconds(10));

        assertTrue(grant.isCurrentAt(NOW.plusSeconds(1), 4, 8));
        assertFalse(grant.isCurrentAt(NOW.plusSeconds(1), 3, 8));
        assertFalse(grant.isCurrentAt(NOW.plusSeconds(10), 4, 8));
    }

    private static SoftwareComponentInstanceReference reference() {
        return new SoftwareComponentInstanceReference("Harmonia",
                Topic.fromCanonicalNameWithVersion("Domain=Health.Owner=Harmonia.Service:000\\.001=Ergon"),
                UUID.fromString("123e4567-e89b-42d3-a456-426614174001"));
    }
}