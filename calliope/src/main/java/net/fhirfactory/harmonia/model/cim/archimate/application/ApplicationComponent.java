/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.fhirfactory.harmonia.model.cim.archimate.application;

import net.fhirfactory.harmonia.model.cim.ElementDigest;

public class ApplicationComponent extends ApplicationElement {
    public ApplicationComponent() {
        this(ElementDigest.empty());
    }

    public ApplicationComponent(ElementDigest digest) {
        super(digest);
    }
}
