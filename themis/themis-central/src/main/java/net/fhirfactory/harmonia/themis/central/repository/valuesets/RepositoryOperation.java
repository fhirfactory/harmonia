/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository.valuesets;

/** Fixed Central policy operations; caller-provided operation names are never authority. */
public enum RepositoryOperation {
    LOAD,
    READ,
    ROLE_ASSIGN,
    ROLE_REVOKE
}