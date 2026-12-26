/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.qualifiers;

import jakarta.inject.Qualifier;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;

/** CDI selection only. Runtime identity comes from local configuration. */
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
public @interface MeshDomain {
    /** {@return required communications slot} */
    MeshDomainEnum value();
}
