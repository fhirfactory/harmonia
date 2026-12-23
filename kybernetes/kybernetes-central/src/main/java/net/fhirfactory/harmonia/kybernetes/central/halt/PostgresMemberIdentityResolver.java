/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.sql.SQLException;

/** Resolves a live PostgreSQL server address to one explicitly configured HA member identity. */
@FunctionalInterface
public interface PostgresMemberIdentityResolver {
    /**
     * Returns the configured member ID or fails closed when the server address is unknown.
     *
     * @param serverAddress exact address reported by the connected PostgreSQL server
     * @return configured member identity
     * @throws SQLException if no exact mapping is established
     */
    String memberIdFor(String serverAddress) throws SQLException;
}