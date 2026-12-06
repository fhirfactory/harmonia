/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.api.facts;

/** Host-owned source for operation context that cannot be established from caller fields alone. */
@FunctionalInterface
public interface AuthorisationContextFactsSource extends TrustedRequestContextFactsProvider {
}