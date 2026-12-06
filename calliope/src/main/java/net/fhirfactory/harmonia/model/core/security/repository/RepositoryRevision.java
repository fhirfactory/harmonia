/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.security.repository;

import java.util.Objects;

/** Monotonic repository revision bound to a SHA-256 digest of canonical content. */
public record RepositoryRevision(long number, String contentSha256) implements Comparable<RepositoryRevision> {
    /** Requires a positive revision and a lowercase SHA-256 digest. */
    public RepositoryRevision {
        if (number < 1) {
            throw new IllegalArgumentException("number must be positive");
        }
        Objects.requireNonNull(contentSha256, "contentSha256");
        if (!contentSha256.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("contentSha256 must be lowercase SHA-256 hexadecimal");
        }
    }

    @Override
    public int compareTo(RepositoryRevision other) {
        Objects.requireNonNull(other, "other");
        return Long.compare(number, other.number);
    }
}