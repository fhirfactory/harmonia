/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
/**
 * Role-neutral operational entities whose identity and lifecycle do not depend
 * on a workflow implementation. {@link Deltion} stores complete detached
 * representations and common successor rules; workflow-specific assembly and
 * transition validation belong to the workflow model. Managed registration,
 * authorisation, coordination and durable persistence remain runtime concerns.
 */
package net.fhirfactory.harmonia.model.core.operations.entity;

import net.fhirfactory.harmonia.model.core.security.policy.Role;
