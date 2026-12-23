/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
/**
 * Central lifecycle, readiness and trusted-operation request assembly. These services compose existing policy and
 * persistence boundaries; they do not grant authority independently of current Themis decisions.
 */
package net.fhirfactory.harmonia.themis.central.operation;