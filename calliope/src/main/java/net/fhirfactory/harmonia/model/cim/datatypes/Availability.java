/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.DayOfWeek;
import java.util.List;

/**
 * Recurring available times and explicit periods when a party or service is not available.
 * @param availableTime recurring availability entries
 * @param notAvailableTime exceptions during which the party or service is unavailable
 * @param metadata element identifiers and extensions
 */
public record Availability(List<AvailableTime> availableTime, List<NotAvailableTime> notAvailableTime,
        ElementMetadata metadata) implements DataValue {
    /** Normalizes entry lists and rejects an empty availability value.
     * @param availableTime recurring availability entries
     * @param notAvailableTime unavailable-period exceptions
     * @param metadata element identifiers and extensions
     * @throws IllegalArgumentException if no availability, exception, or child metadata is present
     */
    public Availability {
        availableTime = Checks.list(availableTime, "availableTime");
        notAvailableTime = Checks.list(notAvailableTime, "notAvailableTime");
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata);
        if (availableTime.isEmpty() && notAvailableTime.isEmpty() && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Availability is not a valid FHIR element (ele-1)");
        }
    }

    /** Creates availability without explicit element metadata.
     * @param availableTime recurring availability entries
     * @param notAvailableTime unavailable-period exceptions
     */
    public Availability(List<AvailableTime> availableTime, List<NotAvailableTime> notAvailableTime) {
        this(availableTime, notAvailableTime, ElementMetadata.empty());
    }

    /**
     * One recurring availability rule, optionally limited to weekdays and a time-of-day interval.
     * @param daysOfWeek days on which the rule applies, in supplied order
     * @param allDay whether the rule covers the whole day
     * @param availableStartTime start of the available time interval
     * @param availableEndTime end of the available time interval
     * @param metadata element identifiers and extensions, including metadata for absent primitive occurrences
     */
    public record AvailableTime(List<DayOfWeek> daysOfWeek, Boolean allDay,
            FhirTime availableStartTime, FhirTime availableEndTime, ElementMetadata metadata) {
        /** Validates primitive metadata and the all-day versus bounded-time constraint.
         * @param daysOfWeek days on which the rule applies, in supplied order
         * @param allDay whether the rule covers the whole day
         * @param availableStartTime start of the available time interval
         * @param availableEndTime end of the available time interval
         * @param metadata element identifiers and extensions
         * @throws IllegalArgumentException if all-day availability has a time bound or the entry has no content
         */
        public AvailableTime {
            metadata = metadata == null ? ElementMetadata.empty() : metadata;
            daysOfWeek = Checks.primitiveList(daysOfWeek, "daysOfWeek", metadata);
            Checks.validatePrimitiveMetadata(metadata, Checks.repeated("daysOfWeek", daysOfWeek),
                    Checks.scalar("allDay", allDay), Checks.scalar("availableStartTime", availableStartTime),
                    Checks.scalar("availableEndTime", availableEndTime));
            if (Boolean.TRUE.equals(allDay)
                    && (Checks.exists(availableStartTime, "availableStartTime", metadata)
                    || Checks.exists(availableEndTime, "availableEndTime", metadata))) {
                throw new IllegalArgumentException("All-day availability cannot include start or end times (av-1)");
            }
            if (daysOfWeek.isEmpty() && allDay == null && availableStartTime == null
                    && availableEndTime == null && !metadata.hasChildContent()) {
                throw new IllegalArgumentException("Empty AvailableTime is not a valid FHIR element (ele-1)");
            }
        }

        /** Creates an availability rule without explicit element metadata.
         * @param daysOfWeek days on which the rule applies, in supplied order
         * @param allDay whether the rule covers the whole day
         * @param availableStartTime start of the available time interval
         * @param availableEndTime end of the available time interval
         */
        public AvailableTime(List<DayOfWeek> daysOfWeek, Boolean allDay,
                FhirTime availableStartTime, FhirTime availableEndTime) {
            this(daysOfWeek, allDay, availableStartTime, availableEndTime, ElementMetadata.empty());
        }

        /** Returns day codes in occurrence order, retaining nulls for extension-only primitive occurrences.
         * @return three-letter lower-case day codes aligned with {@link #daysOfWeek()}
         */
        public List<String> daysOfWeekCodes() {
            return daysOfWeek.stream().map(day -> day == null ? null
                    : day.name().substring(0, 3).toLowerCase(java.util.Locale.ROOT))
                    .toList();
        }
    }

    /**
     * One explicit exception period or narrative reason for unavailability.
     * @param description reason for the unavailability
     * @param during period during which the unavailability applies
     * @param metadata element identifiers and extensions
     */
    public record NotAvailableTime(String description, Period during, ElementMetadata metadata) {
        /** Requires a description, period, or child metadata.
         * @param description reason for the unavailability
         * @param during period during which the unavailability applies
         * @param metadata element identifiers and extensions
         * @throws IllegalArgumentException if no description, period, or child metadata is present
         */
        public NotAvailableTime {
            metadata = metadata == null ? ElementMetadata.empty() : metadata;
            Checks.validatePrimitiveMetadata(metadata, Checks.scalar("description", description));
            if (description == null && during == null && !metadata.hasChildContent()) {
                throw new IllegalArgumentException("NotAvailableTime requires description or during (ele-1)");
            }
        }

        /** Creates an exception without explicit element metadata.
         * @param description reason for the unavailability
         * @param during period during which the unavailability applies
         */
        public NotAvailableTime(String description, Period during) {
            this(description, during, ElementMetadata.empty());
        }
    }
}