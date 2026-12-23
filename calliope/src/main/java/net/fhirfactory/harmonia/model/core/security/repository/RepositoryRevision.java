/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.security.repository;

import java.util.Objects;
/**
 * Immutable repository sequence and digest binding for one canonical policy-content snapshot. The sequence
 * supports stale/newer comparisons while the SHA-256 digest binds the exact content bytes; equality of the
 * sequence number alone is not proof that two nodes hold identical repository content.
 */
public record RepositoryRevision(long number, String contentSha256) implements Comparable<RepositoryRevision> {
    /**
     * Rejects revisions that cannot identify a canonical repository snapshot unambiguously.
     *
     * @param number positive monotonic repository revision number
     * @param contentSha256 lowercase hexadecimal SHA-256 digest of canonical repository content
     * @throws IllegalArgumentException if the number is not positive or the digest is not 64 lowercase hex characters
     * @throws NullPointerException if the digest is {@code null}
     */
    public RepositoryRevision {
        if (number < 1) {
            throw new IllegalArgumentException("number must be positive");
        }
        Objects.requireNonNull(contentSha256, "contentSha256");
        if (!contentSha256.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("contentSha256 must be lowercase SHA-256 hexadecimal");
        }
    }

    /**
     * Orders revisions by sequence number; callers needing content identity must compare the digest as well.
     *
     * @param other revision to compare with
     * @return a negative, zero, or positive value according to the sequence-number ordering
     * @throws NullPointerException if {@code other} is {@code null}
     */
    @Override
    public int compareTo(RepositoryRevision other) {
        Objects.requireNonNull(other, "other");
        return Long.compare(number, other.number);
    }
}