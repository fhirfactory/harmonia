/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.satellite.authority;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;

/** Immutable local policy/revision pair captured for one bounded decision. */
public record LocalPolicyAuthority(PolicyRepositoryContent content, RepositoryRevision revision) {
    public LocalPolicyAuthority {
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(revision, "revision");
    }
}