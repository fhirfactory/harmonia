/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.launch;

import java.util.Objects;
import net.fhirfactory.harmonia.themis.api.passport.PassportAuthority;
import net.fhirfactory.harmonia.themis.api.repository.PolicyRepositoryManagement;
import net.fhirfactory.harmonia.themis.central.distribution.JGroupsCentralNode;
import net.fhirfactory.harmonia.themis.central.eligibility.IdentityRoleAssignmentService;
import net.fhirfactory.harmonia.themis.central.operation.CentralOperationalGate;
import net.fhirfactory.harmonia.themis.central.operation.datatypes.CentralStatusReport;

/**
 * Owns the assembled Central services and transport for one JVM. Closing the runtime first withdraws readiness, then
 * closes JGroups so no new signed authority is published by this process.
 */
public final class CentralRuntime implements AutoCloseable {
    private final String centralNodeId;
    private final JGroupsCentralNode controlNode;
    private final CentralOperationalGate operationalGate;
    private final PolicyRepositoryManagement repositoryManagement;
    private final PassportAuthority passportAuthority;
    private final IdentityRoleAssignmentService roleAssignments;

    CentralRuntime(String centralNodeId, JGroupsCentralNode controlNode, CentralOperationalGate operationalGate,
                   PolicyRepositoryManagement repositoryManagement, PassportAuthority passportAuthority,
                   IdentityRoleAssignmentService roleAssignments) {
        this.centralNodeId = Objects.requireNonNull(centralNodeId, "centralNodeId");
        this.controlNode = Objects.requireNonNull(controlNode, "controlNode");
        this.operationalGate = Objects.requireNonNull(operationalGate, "operationalGate");
        this.repositoryManagement = Objects.requireNonNull(repositoryManagement, "repositoryManagement");
        this.passportAuthority = Objects.requireNonNull(passportAuthority, "passportAuthority");
        this.roleAssignments = Objects.requireNonNull(roleAssignments, "roleAssignments");
    }

    /**
     * Returns the local deployment identity used to attribute signed heartbeat and process status.
     *
     * @return configured Central node identity
     */
    public String centralNodeId() {
        return centralNodeId;
    }

    /**
     * Exposes the provider-independent repository contract to an in-process management adapter.
     *
     * @return repository lifecycle service
     */
    public PolicyRepositoryManagement repositoryManagement() {
        return repositoryManagement;
    }

    /**
     * Exposes the provider-independent Passport lifecycle contract to an in-process management adapter.
     *
     * @return Passport lifecycle service
     */
    public PassportAuthority passportAuthority() {
        return passportAuthority;
    }

    /**
     * Exposes the governed Role eligibility lifecycle service guarded by current Central readiness.
     *
     * @return Role assignment and withdrawal service
     */
    public IdentityRoleAssignmentService roleAssignments() {
        return roleAssignments;
    }

    /**
     * Returns current local readiness, not a distributed Kybernetes clearance.
     *
     * @return safe local status and readiness facts
     */
    public CentralStatusReport status() {
        return operationalGate.statusReport();
    }

    /** Stops local readiness and withdraws JGroups publication. */
    @Override
    public void close() {
        operationalGate.stop();
        controlNode.close();
    }
}