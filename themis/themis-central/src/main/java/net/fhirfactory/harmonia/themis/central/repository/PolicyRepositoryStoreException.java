/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.central.repository;

/** Safe persistence-boundary failure; details must not include policy bytes or PHI. */
public class PolicyRepositoryStoreException extends RuntimeException {
    public PolicyRepositoryStoreException(String message) {
        super(message);
    }

    public PolicyRepositoryStoreException(String message, Throwable cause) {
        super(message, cause);
    }
}