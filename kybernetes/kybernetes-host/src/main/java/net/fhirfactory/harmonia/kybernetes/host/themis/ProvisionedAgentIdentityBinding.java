/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.themis;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;

/**
 * Deployment-provisioned binding between a Themis-verified Passport identity and the Kybernetes component instances
 * that identity may act for on the CP-Mesh.
 *
 * <p><b>Why it exists.</b> Themis decides whether an identity holding a selected Role may perform an Agent
 * operation at all. It does not know which registered component instance a request claims to speak for. Without
 * this binding, any Agent Passport could register, heartbeat or report observations for another component's
 * identity. The binding closes that gap without adding policy: it is configuration owned by deployment.</p>
 *
 * <p><b>Ordering.</b> Routes evaluate it only after an affirmative Themis decision for the same {@link SignedPassport};
 * the identity read here is therefore the identity whose signature and currency Themis has just verified.</p>
 *
 * <p><b>Failure behaviour.</b> Unknown identity, unknown instance, absent arguments or a Passport without an
 * identity are all denied. The mapping is immutable after construction.</p>
 */
public final class ProvisionedAgentIdentityBinding
        implements BiPredicate<SignedPassport, SoftwareComponentInstanceReference> {
    private final Map<String, Set<String>> instancesByIdentity;

    /**
     * Freezes the deployment-provisioned map from verified Themis identity to permitted instances.
     *
     * @param instancesByIdentity verified Themis identity IDs mapped to the component instances each may represent
     * @throws NullPointerException if the map, a key or a value is absent
     * @throws IllegalArgumentException if an identity maps to no instance
     */
    public ProvisionedAgentIdentityBinding(Map<String, Set<SoftwareComponentInstanceReference>> instancesByIdentity) {
        Objects.requireNonNull(instancesByIdentity, "instancesByIdentity");
        this.instancesByIdentity = instancesByIdentity.entrySet().stream().collect(Collectors.toUnmodifiableMap(
                entry -> requireIdentity(entry.getKey()),
                entry -> canonical(entry.getValue())));
    }

    /**
     * @param passport Passport already authorised by the host-local Themis Satellite for this operation
     * @param claimed component instance named by the request
     * @return true only if deployment provisioned exactly this instance for the Passport identity
     *         (Themis authorisation remains a separate required check)
     */
    @Override
    public boolean test(SignedPassport passport, SoftwareComponentInstanceReference claimed) {
        if (passport == null || passport.passport() == null || claimed == null) {
            return false;
        }
        Set<String> permitted = instancesByIdentity.get(passport.passport().identityId());
        return permitted != null && permitted.contains(claimed.toCanonicalString());
    }

    /** Rejects an unbound identity key; an empty binding would turn configuration omission into no explicit scope. */
    private static String requireIdentity(String identityId) {
        if (identityId == null || identityId.isBlank()) {
            throw new IllegalArgumentException("identity ID is required");
        }
        return identityId;
    }

    /** Converts canonical instance references to immutable exact-match keys used after Themis validates a Passport. */
    private static Set<String> canonical(Set<SoftwareComponentInstanceReference> references) {
        Objects.requireNonNull(references, "references");
        if (references.isEmpty()) {
            throw new IllegalArgumentException("an identity binding requires at least one instance");
        }
        return references.stream().map(reference -> Objects.requireNonNull(reference, "reference")
                .toCanonicalString()).collect(Collectors.toUnmodifiableSet());
    }
}
