package net.fhirfactory.harmonia.model.cim.datatypes;

import java.time.DayOfWeek;
import java.util.List;

/** Repeated, grouped availability and not-available periods. */
public record Availability(List<AvailableTime> availableTime, List<NotAvailableTime> notAvailableTime,
        ElementMetadata metadata) implements DataValue {
    public Availability {
        availableTime = Checks.list(availableTime, "availableTime");
        notAvailableTime = Checks.list(notAvailableTime, "notAvailableTime");
        metadata = metadata == null ? ElementMetadata.empty() : metadata;
        Checks.validatePrimitiveMetadata(metadata);
        if (availableTime.isEmpty() && notAvailableTime.isEmpty() && !metadata.hasChildContent()) {
            throw new IllegalArgumentException("Empty Availability is not a valid FHIR element (ele-1)");
        }
    }

    public Availability(List<AvailableTime> availableTime, List<NotAvailableTime> notAvailableTime) {
        this(availableTime, notAvailableTime, ElementMetadata.empty());
    }

    public record AvailableTime(List<DayOfWeek> daysOfWeek, Boolean allDay,
            FhirTime availableStartTime, FhirTime availableEndTime, ElementMetadata metadata) {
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

        public AvailableTime(List<DayOfWeek> daysOfWeek, Boolean allDay,
                FhirTime availableStartTime, FhirTime availableEndTime) {
            this(daysOfWeek, allDay, availableStartTime, availableEndTime, ElementMetadata.empty());
        }

        public List<String> daysOfWeekCodes() {
            return daysOfWeek.stream().map(day -> day == null ? null
                    : day.name().substring(0, 3).toLowerCase(java.util.Locale.ROOT))
                    .toList();
        }
    }

    public record NotAvailableTime(String description, Period during, ElementMetadata metadata) {
        public NotAvailableTime {
            metadata = metadata == null ? ElementMetadata.empty() : metadata;
            Checks.validatePrimitiveMetadata(metadata, Checks.scalar("description", description));
            if (description == null && during == null && !metadata.hasChildContent()) {
                throw new IllegalArgumentException("NotAvailableTime requires description or during (ele-1)");
            }
        }

        public NotAvailableTime(String description, Period during) {
            this(description, during, ElementMetadata.empty());
        }
    }
}