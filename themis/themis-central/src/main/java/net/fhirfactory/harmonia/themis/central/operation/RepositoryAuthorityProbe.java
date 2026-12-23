/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.operation;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.central.operation.valuesets.CentralRepositoryHealth;
import net.fhirfactory.harmonia.themis.central.repository.JdbcPolicyRepositoryStore;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

/** Verifies effective repository integrity and observes both HA members after local access failure. */
public final class RepositoryAuthorityProbe {
    private final JdbcPolicyRepositoryStore store;
    private final PolicyRepositoryCodec codec;
    private final PolicyValidator validator;
    private final List<PostgresMemberProbe> members;
    private final AtomicReference<List<PostgresMemberProbe.Result>> lastMemberResults =
            new AtomicReference<>(List.of());

    /**
     * Binds the effective-authority verifier to zero or exactly two independent member probes.
     *
     * @throws IllegalArgumentException if a partial or unsupported HA member set is configured
     */
    public RepositoryAuthorityProbe(JdbcPolicyRepositoryStore store, PolicyRepositoryCodec codec,
                                    PolicyValidator validator, List<PostgresMemberProbe> members) {
        this.store = Objects.requireNonNull(store, "store");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.members = List.copyOf(Objects.requireNonNull(members, "members"));
        if (!this.members.isEmpty() && this.members.size() != 2) {
            throw new IllegalArgumentException("HA health requires exactly two independent PostgreSQL members");
        }
    }

    /** Re-reads the effective revision for every gate check and never promotes an unverified local observation. */
    public CentralRepositoryHealth health() {
        final java.util.Optional<net.fhirfactory.harmonia.themis.central.repository.datatypes.StoredPolicyRevision>
                effective;
        try {
            effective = store.current();
        } catch (RuntimeException unavailable) {
            if (isInvalidPersistedRevision(unavailable)) {
                return CentralRepositoryHealth.INTEGRITY_FAILURE;
            }
            return classifyUnavailable();
        }
        if (effective.isEmpty()) {
            try {
                boolean committedRevisionExists = store.latestCommitted().isPresent();
                lastMemberResults.set(List.of());
                return committedRevisionExists ? CentralRepositoryHealth.NO_ELIGIBLE_REVISION
                        : CentralRepositoryHealth.UNAVAILABLE;
            } catch (RuntimeException unavailable) {
                if (isInvalidPersistedRevision(unavailable)) {
                    return CentralRepositoryHealth.INTEGRITY_FAILURE;
                }
                return classifyUnavailable();
            }
        }
        lastMemberResults.set(List.of());
        try {
            PolicyRepositoryContent content = codec.decode(effective.get().canonicalContent());
            return validator.validate(content).valid()
                    && codec.sha256(content).equals(effective.get().revision().contentSha256())
                    ? CentralRepositoryHealth.AVAILABLE : CentralRepositoryHealth.INTEGRITY_FAILURE;
        } catch (RuntimeException invalid) {
            return CentralRepositoryHealth.INTEGRITY_FAILURE;
        }
    }

    private CentralRepositoryHealth classifyUnavailable() {
        List<PostgresMemberProbe.Result> observations = members.stream().map(PostgresMemberProbe::probe).toList();
        lastMemberResults.set(observations);
        // Only positive TCP refusal observations from both configured members establish pair loss; rejection and
        // uncertainty keep this Central locally withheld without asserting a global repository outage.
        return observations.size() == 2 && observations.stream()
                .allMatch(result -> result == PostgresMemberProbe.Result.UNREACHABLE)
                ? CentralRepositoryHealth.HA_PAIR_LOST : CentralRepositoryHealth.UNAVAILABLE;
    }

    private static boolean isInvalidPersistedRevision(RuntimeException failure) {
        for (Throwable cause = failure; cause != null && cause.getCause() != cause; cause = cause.getCause()) {
            if (cause instanceof IllegalArgumentException || cause instanceof NullPointerException) {
                return true;
            }
        }
        return false;
    }

    /** @return observations from the last local endpoint failure, in configured member order */
    public List<PostgresMemberProbe.Result> lastMemberResults() {
        return lastMemberResults.get();
    }
}