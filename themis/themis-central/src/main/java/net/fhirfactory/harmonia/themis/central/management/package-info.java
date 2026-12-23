/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
/**
 * Central-side adapters for the transport-neutral Core management protocol. Endpoints delegate to existing application
 * contracts and enforce lifecycle readiness before dispatch; they do not treat JGroups membership as policy authority.
 */
package net.fhirfactory.harmonia.themis.central.management;