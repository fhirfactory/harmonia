/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Base type for ArchiMate elements that express enterprise strategy. */
public abstract class StrategyElement extends Element {
    /** Creates a strategy element without digest entries. */
    public StrategyElement() {
        this(ElementDigest.empty());
    }

    /** Creates a strategy element with its structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    protected StrategyElement(ElementDigest digest) {
        super(digest);
    }
}
