/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.satellite.authority;

import java.util.Objects;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
/**
 * Immutable pair of complete policy content and its exact repository revision captured from Satellite's atomic
 * active state. Keeping them together prevents one decision from combining a verified policy body with a different
 * heartbeat revision; the capture is valid only for the surrounding disconnected-operation window.
 */
public record LocalPolicyAuthority(PolicyRepositoryContent content, RepositoryRevision revision) {
    /**
     * Requires both parts of the verified active authority snapshot.
     *
     * @param content complete policy content captured from active state
     * @param revision exact sequence and digest that identify the content
     * @throws NullPointerException if either part is {@code null}
     */
    public LocalPolicyAuthority {
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(revision, "revision");
    }
}