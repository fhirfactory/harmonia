/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Mutable declaration associating a solution owner, solution, and component specifications.
 *
 * <p>This supplied input directly extends {@link ConfigurationFile} and inherits its single
 * writable file name, declaration version, and opaque checksum. It is not a runtime identity,
 * effective configuration, or security grant. A caller may populate and reassign fields during
 * assembly; the owner reference is intentionally mutable and shared when returned. The immutable
 * Concept and Role {@link Topic} values are retained independently and in their supplied forms,
 * without imposing a common path shape or deriving one from the other.</p>
 */
public class SoftwareComponentConfigurationFile extends ConfigurationFile {
    /** Mutable declared owner; this association conveys no permission or authenticated identity. */
    private SolutionOwner solutionOwner;
    /** Supplied solution name; it is not resolved to a runtime namespace. */
    private String solutionName;
    /** Supplied immutable Concept Topic, independent of the component Role. */
    private Topic componentConcept;
    /** Supplied immutable Role Topic, independent of the component Concept. */
    private Topic componentRole;
    /** Human-readable supplied purpose of the declared component. */
    private String componentDescription;

    /** Creates an initially empty component declaration for incremental population. */
    public SoftwareComponentConfigurationFile() {
    }

    /**
     * Returns the currently declared mutable owner value.
     *
     * @return the owner reference, or {@code null} before assignment
     */
    public SolutionOwner getSolutionOwner() {
        return solutionOwner;
    }

    /**
     * Replaces the owner declaration without granting permissions or copying its contact fields.
     *
     * @param solutionOwner mutable supplied owner, or {@code null} to clear the declaration
     */
    public void setSolutionOwner(SolutionOwner solutionOwner) {
        this.solutionOwner = solutionOwner;
    }

    /**
     * Returns the declared solution name, if present.
     *
     * @return supplied solution name, or {@code null} before assignment
     */
    public String getSolutionName() {
        return solutionName;
    }

    /**
     * Replaces the declared solution name without resolving runtime identity.
     *
     * @param solutionName supplied solution name; {@code null} clears the declaration
     */
    public void setSolutionName(String solutionName) {
        this.solutionName = solutionName;
    }

    /**
     * Returns the supplied immutable component Concept independently of its Role.
     *
     * @return the Concept Topic, or {@code null} before assignment
     */
    public Topic getComponentConcept() {
        return componentConcept;
    }

    /**
     * Replaces the supplied Concept Topic without parsing or constraining its path shape.
     *
     * @param componentConcept immutable Concept Topic, or {@code null} to clear the declaration
     */
    public void setComponentConcept(Topic componentConcept) {
        this.componentConcept = componentConcept;
    }

    /**
     * Returns the supplied immutable component Role independently of its Concept.
     *
     * @return the Role Topic, or {@code null} before assignment
     */
    public Topic getComponentRole() {
        return componentRole;
    }

    /**
     * Replaces the supplied Role Topic without deriving identity or granting security authority.
     *
     * @param componentRole immutable Role Topic, or {@code null} to clear the declaration
     */
    public void setComponentRole(Topic componentRole) {
        this.componentRole = componentRole;
    }

    /**
     * Returns the human-readable declared purpose, if present.
     *
     * @return supplied component description, or {@code null} before assignment
     */
    public String getComponentDescription() {
        return componentDescription;
    }

    /**
     * Replaces the human-readable purpose of the declared component.
     *
     * @param componentDescription supplied description; {@code null} clears the declaration
     */
    public void setComponentDescription(String componentDescription) {
        this.componentDescription = componentDescription;
    }
}