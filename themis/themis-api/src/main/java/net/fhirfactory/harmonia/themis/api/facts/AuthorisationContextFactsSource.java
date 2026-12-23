/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.api.facts;

/**
 * Specialised host-owned source for trusted operation-context facts that cannot be established from request
 * fields alone. Implementations derive facts from the receiving boundary and must return an explicit
 * unavailable/invalid status when their authority source cannot establish them.
 */
@FunctionalInterface
public interface AuthorisationContextFactsSource extends TrustedRequestContextFactsProvider {
}