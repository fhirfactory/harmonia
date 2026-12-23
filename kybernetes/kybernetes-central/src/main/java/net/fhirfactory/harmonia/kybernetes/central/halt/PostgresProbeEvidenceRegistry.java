/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Transient bounded registry for authenticated probe batches received over the protected Central mesh. It retains
 * only the latest accepted batch per configured Central process and prunes expired evidence; PostgreSQL remains the
 * durable authority for Kybernetes state.
 */
public final class PostgresProbeEvidenceRegistry {
    private final String deploymentScope;
    private final Set<String> expectedMemberIds;
    private final Set<String> trustedCentralIds;
    private final Duration maximumEvidenceAge;
    private final Clock clock;
    private final Map<String, PostgresProbeBatch> latestByCentral = new HashMap<>();

    /**
     * Binds the exact pair and Central sender identities allowed to contribute live probe evidence.
     *
     * @param deploymentScope expected deployment
     * @param expectedMemberIds exact configured PostgreSQL pair
     * @param trustedCentralIds authenticated observer identities
     * @param maximumEvidenceAge maximum accepted batch/row age
     * @param clock trusted time source
     * @throws NullPointerException if an argument is null
     * @throws IllegalArgumentException if scope, pair, observer set, or age is invalid
     */
    public PostgresProbeEvidenceRegistry(String deploymentScope, Set<String> expectedMemberIds,
                                         Set<String> trustedCentralIds, Duration maximumEvidenceAge,
                                         Clock clock) {
        this.deploymentScope = Objects.requireNonNull(deploymentScope, "deploymentScope");
        this.expectedMemberIds = Set.copyOf(Objects.requireNonNull(expectedMemberIds, "expectedMemberIds"));
        this.trustedCentralIds = Set.copyOf(Objects.requireNonNull(trustedCentralIds, "trustedCentralIds"));
        this.maximumEvidenceAge = Objects.requireNonNull(maximumEvidenceAge, "maximumEvidenceAge");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (!deploymentScope.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")
                || this.expectedMemberIds.size() != 2 || this.trustedCentralIds.size() < 2
                || maximumEvidenceAge.isZero() || maximumEvidenceAge.isNegative()) {
            throw new IllegalArgumentException("probe registry configuration is invalid");
        }
    }

    /**
     * Accepts a batch only when its mesh sender, embedded observer and exact pair scope agree. Older batches and
     * same-time regressions are ignored; accepted rows are still rechecked for freshness when read.
     *
     * @param authenticatedSenderId Central identity established by the protected mesh transport
     * @param batch decoded probe batch
     * @return true only when the batch replaces the current observer sample
     * @throws NullPointerException if an argument is null
     */
    public synchronized boolean accept(String authenticatedSenderId, PostgresProbeBatch batch) {
        Objects.requireNonNull(authenticatedSenderId, "authenticatedSenderId");
        Objects.requireNonNull(batch, "batch");
        var now = clock.instant();
        if (!trustedCentralIds.contains(authenticatedSenderId)
                || !authenticatedSenderId.equals(batch.sourceCentralId())
                || !deploymentScope.equals(batch.deploymentScope())
                || batch.issuedAt().isAfter(now)
                || batch.issuedAt().isBefore(now.minus(maximumEvidenceAge))
                || !batch.memberEvidence().stream().map(DatabaseMemberEvidence::memberId)
                .collect(java.util.stream.Collectors.toSet()).equals(expectedMemberIds)) {
            return false;
        }
        PostgresProbeBatch prior = latestByCentral.get(authenticatedSenderId);
        if (prior != null && (batch.issuedAt().isBefore(prior.issuedAt())
                || batch.issuedAt().equals(prior.issuedAt()) && batch.memberEvidence().stream().anyMatch(row ->
                prior.memberEvidence().stream().filter(old -> old.memberId().equals(row.memberId()))
                        .anyMatch(old -> row.observedAt().isBefore(old.observedAt()))))) {
            return false;
        }
        latestByCentral.put(authenticatedSenderId, batch);
        return true;
    }

    /**
     * Returns only current evidence after pruning stale batches; state remains process-local and disposable.
     *
     * @return immutable current member samples from configured observers
     */
    public synchronized List<DatabaseMemberEvidence> currentEvidence() {
        var now = clock.instant();
        latestByCentral.values().removeIf(batch -> batch.issuedAt().isBefore(now.minus(maximumEvidenceAge))
                || batch.memberEvidence().stream().noneMatch(row -> row.isCurrentAt(now)));
        List<DatabaseMemberEvidence> evidence = new ArrayList<>();
        latestByCentral.values().forEach(batch -> batch.memberEvidence().stream()
                .filter(row -> row.isCurrentAt(now) && !row.observedAt().isBefore(now.minus(maximumEvidenceAge)))
                .forEach(evidence::add));
        return List.copyOf(evidence);
    }

    /**
     * Returns the exact configured observer set used by the writer timeline fence.
     *
     * @return immutable configured observer identities
     */
    public Set<String> trustedCentralIds() {
        return trustedCentralIds;
    }
}