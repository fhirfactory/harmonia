package net.fhirfactory.harmonia.model.cim.datatypes;

/** Supported FHIR-shaped values usable in implemented choice positions. */
public sealed interface DataValue permits PrimitiveValue, FhirDate, FhirDateTime, FhirInstant, FhirTime,
        Canonical, PositiveInt, UnsignedInt, Coding, CodeableConcept, Identifier, Reference, Quantity,
        SimpleQuantity, Range, Ratio, Period, HumanName, Address, ContactPoint, ExtendedContactDetail, Availability {
}