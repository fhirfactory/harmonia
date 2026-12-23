/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim.datatypes;

/** Identifies the FHIR primitive lexical domain validated by {@link PrimitiveValue}. */
public enum PrimitiveType {
    /** FHIR boolean literal, {@code true} or {@code false}. */
    BOOLEAN,
    /** Signed FHIR integer within the Java {@code int} range. */
    INTEGER,
    /** Decimal literal retained as supplied. */
    DECIMAL,
    /** String primitive; an empty lexical string is permitted. */
    STRING,
    /** Non-whitespace FHIR code token. */
    CODE,
    /** URI primitive. */
    URI,
    /** Absolute URL primitive. */
    URL,
    /** Canonical definition reference, optionally versioned or fragment-qualified. */
    CANONICAL,
    /** FHIR identifier primitive with its length and character constraints. */
    ID,
    /** OID represented as a {@code urn:oid:} URI. */
    OID,
    /** UUID represented as a {@code urn:uuid:} URI. */
    UUID,
    /** Date primitive supporting year, month, or day precision. */
    DATE,
    /** Date or date-time primitive supporting partial date precision. */
    DATETIME,
    /** Complete date-time primitive requiring seconds and an offset. */
    INSTANT,
    /** Time-of-day primitive with seconds. */
    TIME,
    /** Positive integer primitive, strictly greater than zero. */
    POSITIVE_INT,
    /** Unsigned integer primitive, zero or greater. */
    UNSIGNED_INT
}