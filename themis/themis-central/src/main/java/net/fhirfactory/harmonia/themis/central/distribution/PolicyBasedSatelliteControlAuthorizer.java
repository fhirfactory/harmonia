/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution;

import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.identity.VerifiedIdentity;
import net.fhirfactory.harmonia.themis.central.distribution.valuesets.SatelliteControlOperation;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleEligibility;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationPolicy;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;

/**
 * Re-evaluates the Satellite Agent Role for each control action against the exact current repository revision. A
 * configured deployment node-to-identity binding is checked before eligibility or policy evaluation, and any missing
 * input, lookup failure or non-permit result is denied.
 */
public final class PolicyBasedSatelliteControlAuthorizer implements SatelliteControlAuthorizer {
    private static final String SATELLITE_ROLE_ID = "role.themis-satellite-agent";
    private final IdentityRoleEligibility roleEligibility;
    private final CentralOperationPolicy operationPolicy;
    private final PolicyAdjudicator adjudicator;
    private final Map<String, String> nodeIdentityBindings;

    /**
     * Configures current identity eligibility, release-governed request generation and protected node bindings.
     *
     * @param roleEligibility durable lookup of current identity-to-Role assignments
     * @param operationPolicy request and adjudication boundary built from the governed vocabulary
     * @param nodeIdentityBindings protected map of transport node ID to verified external identity ID
     * @throws NullPointerException if a dependency or bindings map is absent
     * @throws IllegalArgumentException if a node or identity binding is malformed or the map is empty
     */
    public PolicyBasedSatelliteControlAuthorizer(IdentityRoleEligibility roleEligibility,
                                                 CentralOperationPolicy operationPolicy,
                                                 Map<String, String> nodeIdentityBindings) {
        this.roleEligibility = Objects.requireNonNull(roleEligibility, "roleEligibility");
        this.operationPolicy = Objects.requireNonNull(operationPolicy, "operationPolicy");
        this.adjudicator = operationPolicy.adjudicator();
        Objects.requireNonNull(nodeIdentityBindings, "nodeIdentityBindings");
        if (nodeIdentityBindings.isEmpty() || nodeIdentityBindings.entrySet().stream().anyMatch(entry ->
                !validNodeId(entry.getKey()) || !validIdentityId(entry.getValue()))) {
            throw new IllegalArgumentException("node-to-identity bindings must contain valid protected values");
        }
        this.nodeIdentityBindings = Map.copyOf(nodeIdentityBindings);
    }

    /**
     * Requires exact deployment binding, current Satellite Role eligibility and a Core PERMIT for this action.
     *
     * @param identity verified identity supplied by Central's identity verifier
     * @param satelliteNodeId configured node identity asserted over authenticated JGroups membership
     * @param operation fixed control action being evaluated
     * @param currentContent complete current repository content
     * @param currentRevision established revision for that exact content
     * @return true only when every authority check succeeds
     */
    @Override
    public boolean authorize(VerifiedIdentity identity, String satelliteNodeId, SatelliteControlOperation operation,
                             PolicyRepositoryContent currentContent, RepositoryRevision currentRevision) {
        if (identity == null || operation == null || currentContent == null || currentRevision == null) {
            return false;
        }
        try {
            if (!Objects.equals(nodeIdentityBindings.get(satelliteNodeId), identity.identityId())
                    || !roleEligibility.isEligible(identity, SATELLITE_ROLE_ID, currentContent)) {
                return false;
            }
            var request = operationPolicy.satelliteRequest(operation, satelliteNodeId);
            return adjudicator.adjudicate(currentContent, currentRevision, SATELLITE_ROLE_ID, request).outcome()
                    == DecisionOutcome.PERMIT;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private static boolean validNodeId(String value) {
        return value != null && value.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
    }

    private static boolean validIdentityId(String value) {
        return value != null && value.matches("oidc:[0-9a-f]{64}");
    }
}