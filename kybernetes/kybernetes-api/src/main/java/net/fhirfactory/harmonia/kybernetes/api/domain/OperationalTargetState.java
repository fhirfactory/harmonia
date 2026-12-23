/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable target content submitted by an authorised administrator. Revision
 * identity and activation are stored separately by Central and are not inferred
 * from caller-controlled XML fields.
 *
 * @param targetId stable target document identity
 * @param requirements complete administrator-declared required capabilities
 */
public record OperationalTargetState(String targetId, List<ComponentRequirement> requirements) {
    /**
     * Validates target identifiers, unique requirements and complete acyclic declared dependencies. Completeness is
     * bounded by the administrator's declaration: this value does not infer obligations from runtime queues or other
     * architecture models.
     *
     * @throws NullPointerException if target content is null
     * @throws IllegalArgumentException if identifiers are invalid or dependencies are undeclared or cyclic
     */
    public OperationalTargetState {
        requireIdentifier(targetId, "targetId");
        requirements = List.copyOf(Objects.requireNonNull(requirements, "requirements"));
        if (requirements.isEmpty()) {
            throw new IllegalArgumentException("target must declare at least one requirement");
        }
        Set<String> requirementIds = new HashSet<>();
        for (ComponentRequirement requirement : requirements) {
            Objects.requireNonNull(requirement, "requirement");
            if (!requirementIds.add(requirement.requirementId())) {
                throw new IllegalArgumentException("target contains duplicate requirement identifiers");
            }
        }
        for (ComponentRequirement requirement : requirements) {
            if (!requirementIds.containsAll(requirement.dependsOn())) {
                throw new IllegalArgumentException("target dependency does not identify a declared requirement");
            }
        }
        requireAcyclic(requirements);
    }

    /** Uses a depth-first active path to reject cycles before a target can be persisted or activated. */
    private static void requireAcyclic(List<ComponentRequirement> requirements) {
        Set<String> visited = new HashSet<>();
        Set<String> active = new HashSet<>();
        for (ComponentRequirement requirement : requirements) {
            visit(requirement.requirementId(), requirements, visited, active);
        }
    }

    /** Marks the current DFS path separately from completed nodes so back-edges identify dependency cycles. */
    private static void visit(String id, List<ComponentRequirement> requirements,
                              Set<String> visited, Set<String> active) {
        if (visited.contains(id)) {
            return;
        }
        if (!active.add(id)) {
            throw new IllegalArgumentException("target dependencies contain a cycle");
        }
        requirements.stream().filter(value -> value.requirementId().equals(id)).findFirst()
                .orElseThrow().dependsOn().forEach(dependency -> visit(dependency, requirements, visited, active));
        active.remove(id);
        visited.add(id);
    }

    /** Rejects identifiers that could make target entries ambiguous across XML, persistence, and wire boundaries. */
    private static void requireIdentifier(String value, String field) {
        Objects.requireNonNull(value, field);
        if (!value.matches("[a-z][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException(field + " is malformed");
        }
    }
}