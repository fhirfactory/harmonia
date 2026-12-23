/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.util.List;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Validate the closed R1 audit vocabulary before shared SecurityMetadata normalises a collection. */
public final class AuditMembership {
    private AuditMembership() { }

    /** Only Audit and optional Assurance in the approved editions can be mapped without loss. */
    public static SecurityMetadata checked(List<Topic> raw) {
        var names = List.copyOf(raw).stream().map(Topic::getCanonicalNameWithVersion).toList();
        String audit = AuditParcel.auditCompartmentTopic().getCanonicalNameWithVersion();
        String assurance = AuditParcel.assuranceCompartmentTopic().getCanonicalNameWithVersion();
        if (!names.contains(audit) || names.size() != names.stream().distinct().count()
                || !List.of(audit, assurance).containsAll(names)) {
            throw new IllegalArgumentException("Invalid raw audit compartment assignment");
        }
        return SecurityMetadata.of(names.stream().map(Topic::fromCanonicalNameWithVersion).toList());
    }
}
