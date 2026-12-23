/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.util.List;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;

/**
 * Read-only persistence boundary for committed structured LogEvents. Implementations must treat the effective query
 * and verified Role scope as independent limits, return no uncommitted/raw storage values, and fail the whole request
 * if any candidate cannot be validated for disclosure; this repository is not an authorisation decision point.
 */
@FunctionalInterface
public interface LogEventQueryRepository {
    /**
     * Executes an already-intersected query and independently verifies each result against both supplied limits.
     *
     * @param query effective origin/time bounds derived from untrusted filters and Themis scope
     * @param scope verified root-Role boundary from the permitting Themis revision
     * @return safe immutable events with explicit source provenance; empty means no authorised row matched
     */
    List<RetrievedLogEvent> query(LogEventQuery query, RoleRetrievalScope scope);
}