/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.workflow.entity;

import java.util.UUID;
import net.fhirfactory.harmonia.model.core.operations.entity.Deltion;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Immutable originating-work projection over one validated Deltion.
 * Typed values are decoded during projection and retained so reads require
 * no parsing, mutable state or interaction with the runtime.
 */
public final class Pragma {
    private final Deltion deltion;
    private final Topic concept;
    private final SoftwareComponentInstanceReference whereFrom;
    private final InformationUnitReference input;

    private Pragma(Deltion deltion, Topic concept, SoftwareComponentInstanceReference whereFrom,
                   InformationUnitReference input) {
        this.deltion = deltion;
        this.concept = concept;
        this.whereFrom = whereFrom;
        this.input = input;
    }

    /** Builds a facade for properties decoded and checked by the role assembler. */
    static Pragma fromValidated(Deltion deltion, Topic concept, SoftwareComponentInstanceReference whereFrom,
                                InformationUnitReference input) {
        return new Pragma(deltion, concept, whereFrom, input);
    }

    /** {@return the stable UUID of this originating-work occurrence.} */
    public UUID id() {
        return deltion.id();
    }

    /** {@return the complete undertaking concept of this occurrence.} */
    public Topic concept() {
        return concept;
    }

    /** {@return the producing software-component instance reference.} */
    public SoftwareComponentInstanceReference whereFrom() {
        return whereFrom;
    }

    /** {@return the reference to the exact input IU revision.} */
    public InformationUnitReference input() {
        return input;
    }
}
