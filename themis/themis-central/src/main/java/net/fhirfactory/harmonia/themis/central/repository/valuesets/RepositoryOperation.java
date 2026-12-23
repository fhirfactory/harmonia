/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository.valuesets;

/**
 * Closed set of Central repository and Role-management operations used to select registered host policy contexts.
 * The values describe an operation to authorize; they are not caller-supplied permissions and cannot themselves
 * establish authority.
 */
public enum RepositoryOperation {
    LOAD,
    READ,
    ROLE_ASSIGN,
    ROLE_REVOKE
}