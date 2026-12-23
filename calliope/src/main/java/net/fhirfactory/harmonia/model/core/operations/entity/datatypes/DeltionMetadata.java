/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.operations.entity.datatypes;

import net.fhirfactory.harmonia.model.core.information.entity.datatypes.CacheLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationCoordinates;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ModelChecks;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.OriginMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.PersistenceLifecycleMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;

/**
 * Groups the immutable metadata values supplied for a Deltion representation.
 * Grouping these parameters defines neither storage layout nor authority over
 * the data. In particular, active cache facts and durable lifecycle facts
 * remain independent.
 *
 * @param origin established origin facts
 * @param security information security requirements
 * @param coordinates logical information coordinates
 * @param persistenceLifecycle durable lifecycle facts
 * @param cacheLifecycle current cache manifestation facts
 * @param lastActivity most recent business activity facts
 */
public record DeltionMetadata(OriginMetadata origin, SecurityMetadata security, InformationCoordinates coordinates,
                              PersistenceLifecycleMetadata persistenceLifecycle, CacheLifecycleMetadata cacheLifecycle,
                              ActivityMetadata lastActivity) {
    /**
     * Requires every slot. A governing caller supplies explicit empty values
     * when facts are unknown or inapplicable.
     *
     * @throws InformationModelException when any slot is missing
     */
    public DeltionMetadata {
        ModelChecks.required(origin, "metadata.origin");
        ModelChecks.required(security, "metadata.security");
        ModelChecks.required(coordinates, "metadata.coordinates");
        ModelChecks.required(persistenceLifecycle, "metadata.persistenceLifecycle");
        ModelChecks.required(cacheLifecycle, "metadata.cacheLifecycle");
        ModelChecks.required(lastActivity, "metadata.lastActivity");
    }

    /** Returns a diagnostic label without metadata values. */
    @Override
    public String toString() {
        return "DeltionMetadata";
    }
}
