/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/**
 * Closed family of FHIR-shaped values supported by this model for implemented choice positions.
 * The permitted types preserve their own datatype semantics; this boundary does not represent every FHIR datatype.
 */
public sealed interface DataValue permits PrimitiveValue, FhirDate, FhirDateTime, FhirInstant, FhirTime,
        Canonical, PositiveInt, UnsignedInt, Coding, CodeableConcept, Identifier, Reference, Quantity,
        SimpleQuantity, Range, Ratio, Period, HumanName, Address, ContactPoint, ExtendedContactDetail, Availability {
}