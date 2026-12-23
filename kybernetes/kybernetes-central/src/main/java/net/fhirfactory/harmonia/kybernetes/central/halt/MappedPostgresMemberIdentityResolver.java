/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.sql.SQLException;
import java.util.Map;
import java.util.Objects;

/** Exact configured address-to-member mapping; endpoint identity is never guessed from DNS suffixes. */
public final class MappedPostgresMemberIdentityResolver implements PostgresMemberIdentityResolver {
    private final Map<String, String> memberIdsByAddress;

    /**
     * Binds exact server addresses observed by PostgreSQL's {@code inet_server_addr()}.
     *
     * @param memberIdsByAddress exact address to configured member identity map
     * @throws NullPointerException if the map or any entry is null
     * @throws IllegalArgumentException unless exactly two valid address mappings are supplied
     */
    public MappedPostgresMemberIdentityResolver(Map<String, String> memberIdsByAddress) {
        this.memberIdsByAddress = Map.copyOf(Objects.requireNonNull(memberIdsByAddress, "memberIdsByAddress"));
        if (this.memberIdsByAddress.size() != 2 || this.memberIdsByAddress.entrySet().stream()
                .anyMatch(entry -> entry.getKey().isBlank() || entry.getValue() == null
                || !entry.getValue().matches("[A-Za-z0-9][A-Za-z0-9._:-]{0,127}")
                || entry.getKey().contains(" "))) {
            throw new IllegalArgumentException("exactly two PostgreSQL server addresses are required");
        }
    }

    /**
     * Resolves exact address text without accepting aliases or partial matches.
     *
     * @param serverAddress address reported by the active PostgreSQL connection
     * @return configured HA member identity
     * @throws SQLException if the address is absent or not configured
     */
    @Override
    public String memberIdFor(String serverAddress) throws SQLException {
        if (serverAddress == null) {
            throw new SQLException("POSTGRES_MEMBER_ADDRESS_UNRESOLVED", "08006");
        }
        String memberId = memberIdsByAddress.get(serverAddress);
        if (memberId == null) {
            throw new SQLException("POSTGRES_MEMBER_ID_UNKNOWN", "08006");
        }
        return memberId;
    }
}