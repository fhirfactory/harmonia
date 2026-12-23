/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.repository;

/**
 * Runtime failure at the authoritative repository persistence boundary. Messages may describe the failed operation
 * but must not contain canonical policy bytes, PHI, identity evidence or credentials; callers should preserve typed
 * conflict/uncertain-commit subclasses where retry semantics differ.
 */
public class PolicyRepositoryStoreException extends RuntimeException {
    /**
     * Creates a repository failure without an underlying cause.
     *
     * @param message safe operation-level explanation
     */
    public PolicyRepositoryStoreException(String message) {
        super(message);
    }

    /**
     * Creates a repository failure while retaining the persistence cause for controlled diagnosis.
     *
     * @param message safe operation-level explanation
     * @param cause underlying JDBC or storage failure
     */
    public PolicyRepositoryStoreException(String message, Throwable cause) {
        super(message, cause);
    }
}