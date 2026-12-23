/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
/**
 * Infrastructure-independent Themis application contracts, grouped beneath
 * concept-specific subpackages. The API depends only on JDK abstractions and
 * Calliope model values; policy execution, repository mechanisms, distributed
 * communication, persistence and provider-specific protocol work remain inside
 * the implementing module that owns each responsibility.
 */
package net.fhirfactory.harmonia.themis.api;