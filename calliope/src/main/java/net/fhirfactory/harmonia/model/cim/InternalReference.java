/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

/**
 * Sealed model-local navigation reference. A reference records how a target is designated; it does not fetch, resolve,
 * authorize, or make managed information authoritative.
 */
public sealed interface InternalReference permits Local, Snapshot, Current {
}