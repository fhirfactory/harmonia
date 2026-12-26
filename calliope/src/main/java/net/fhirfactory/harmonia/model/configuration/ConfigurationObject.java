/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

/**
 * Empty extensible base for owner-defined configuration values.
 *
 * <p>Subtypes own their fields, validation, defensive copying, and immutable installed form. This
 * base deliberately supplies no loader, mutable shared state, or generic deep-copy behaviour.</p>
 */
public class ConfigurationObject {

    /** Creates a usable base configuration with no required fields. */
    public ConfigurationObject() {
    }
}