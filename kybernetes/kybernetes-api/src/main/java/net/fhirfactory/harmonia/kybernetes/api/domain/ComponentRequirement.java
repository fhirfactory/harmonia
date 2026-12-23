/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

import java.util.Objects;
import java.util.Set;

/**
 * An explicit minimum capability requirement supplied by the administrator.
 * Dependencies refer only to other declared requirement identifiers; Synkrisis
 * never invents undeclared target obligations.
 *
 * @param requirementId unique administrator-declared obligation identity
 * @param componentId stable registered component identifier to which it applies
 * @param capability required capability identifier
 * @param minimumInstances minimum number of fresh, verified available instances
 * @param dependsOn requirement identifiers this declaration marks as prerequisites
 */
public record ComponentRequirement(String requirementId, String componentId, String capability,
                                   int minimumInstances, Set<String> dependsOn) {
    /**
     * Creates a single-obligation requirement whose identity matches its component identifier.
     *
     * @param componentId stable administrator-facing component identity and requirement identity
     * @param capability required capability identifier
     * @param minimumInstances minimum qualifying instance count
     * @param dependsOn declared prerequisite requirement identifiers
     * @throws NullPointerException if a required value is null
     * @throws IllegalArgumentException if an identifier, capacity, or dependency declaration is invalid
     */
    public ComponentRequirement(String componentId, String capability, int minimumInstances,
                                Set<String> dependsOn) {
        this(componentId, componentId, capability, minimumInstances, dependsOn);
    }

    /**
     * Validates safe identifiers, positive capacity and an immutable dependency set. The declared dependency set is
     * copied so later mutation cannot change the administrator's target semantics.
     *
     * @throws NullPointerException if a required value or dependency set is null
     * @throws IllegalArgumentException if identifiers, capacity, or dependency declaration is invalid
     */
    public ComponentRequirement {
        requireIdentifier(requirementId, "requirementId");
        requireIdentifier(componentId, "componentId");
        requireIdentifier(capability, "capability");
        if (minimumInstances < 1) {
            throw new IllegalArgumentException("minimumInstances must be positive");
        }
        dependsOn = Set.copyOf(Objects.requireNonNull(dependsOn, "dependsOn"));
        if (dependsOn.stream().anyMatch(value -> !validIdentifier(value)) || dependsOn.contains(requirementId)) {
            throw new IllegalArgumentException("dependency identifiers are malformed or self-referential");
        }
    }

    /**
     * Rejects malformed target keys before they enter the immutable requirement graph.
     *
     * @param value candidate target key
     * @param field field name used in the validation error
     * @throws NullPointerException if {@code value} is null
     * @throws IllegalArgumentException if it is outside the shared identifier grammar
     */
    private static void requireIdentifier(String value, String field) {
        Objects.requireNonNull(value, field);
        if (!validIdentifier(value)) {
            throw new IllegalArgumentException(field + " is malformed");
        }
    }

    /**
     * Applies the same bounded identifier grammar used for requirement IDs and capability keys.
     *
     * @param value candidate target key
     * @return true only when the complete bounded grammar matches
     */
    private static boolean validIdentifier(String value) {
        return value != null && value.matches("[a-z][A-Za-z0-9._-]{0,127}");
    }
}