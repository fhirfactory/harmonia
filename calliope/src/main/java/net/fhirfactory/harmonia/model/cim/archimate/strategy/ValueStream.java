/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.archimate.strategy;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

/** Represents a sequence of activities that together create an outcome for a customer or other beneficiary. */
public class ValueStream extends StrategyElement {
    /** Creates a value stream without digest entries. */
    public ValueStream() {
        this(ElementDigest.empty());
    }

    /** Creates a value stream with the supplied structural digest.
     * @param digest ordered matching descriptors associated with this element
     * @throws NullPointerException if {@code digest} is {@code null}
     */
    public ValueStream(ElementDigest digest) {
        super(digest);
    }
}
