/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.operations.entity.datatypes;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ModelChecks;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Records the most recent business check and update and the actor for the
 * most recent activity. The governing operation supplies these facts. Cache
 * access and reconstitution do not record business activity.
 *
 * @param lastCheckInstant time of the last business check, if recorded
 * @param lastUpdateInstant time of the last business update, if recorded
 * @param actor actor of the most recent recorded activity, if any
 */
public record ActivityMetadata(Optional<Instant> lastCheckInstant, Optional<Instant> lastUpdateInstant,
                               Optional<Topic> actor) {
    /**
     * Requires explicit optional values. An actor must accompany a recorded
     * activity and must be absent when neither activity is known.
     *
     * @throws InformationModelException when an optional is null or activity and attribution disagree
     */
    public ActivityMetadata {
        ModelChecks.required(lastCheckInstant, "lastActivity.lastCheckInstant");
        ModelChecks.required(lastUpdateInstant, "lastActivity.lastUpdateInstant");
        ModelChecks.required(actor, "lastActivity.actor");
        if (actor.isPresent() != (lastCheckInstant.isPresent() || lastUpdateInstant.isPresent())) {
            throw InformationModelException.of(InformationFailureCategory.INCONSISTENT_INPUT, "lastActivity.actor");
        }
    }

    /** {@return an activity value with no recorded business event.} */
    public static ActivityMetadata none() {
        return new ActivityMetadata(Optional.empty(), Optional.empty(), Optional.empty());
    }

    /** Compares the recorded times and the complete actor Topic. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof ActivityMetadata metadata
                && lastCheckInstant.equals(metadata.lastCheckInstant)
                && lastUpdateInstant.equals(metadata.lastUpdateInstant)
                && actor.map(Topic::getEntries).equals(metadata.actor.map(Topic::getEntries));
    }

    /** Hashes the recorded times and the complete actor Topic. */
    @Override
    public int hashCode() {
        return Objects.hash(lastCheckInstant, lastUpdateInstant, actor.map(Topic::getEntries));
    }

    /** Returns a diagnostic label without activity or actor data. */
    @Override
    public String toString() {
        return "ActivityMetadata";
    }
}
