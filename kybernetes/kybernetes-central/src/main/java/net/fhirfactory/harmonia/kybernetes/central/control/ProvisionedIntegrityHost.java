/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;

/**
 * Themis side of the protected control plane. Bind one designated principal and
 * instance to one provisioned destination. A renewed Passport may replace the
 * credential but cannot change the assignment. The protected observation owner
 * must remain reachable through restart, independently of transport custody.
 */
public final class ProvisionedIntegrityHost implements ThemisIntegritySender.Host {
    /** Independent local observation and operational authority, supplied by the participating host. */
    public interface Owner {
        /** Recover the qualified original, including the original validity boundary. */
        ThemisIntegrityReport original(UUID occurrence, String reason);
        /** Check live participation, destination and normal or restricted reporting permission. */
        boolean permitted(ThemisIntegrityReport original, String destination);
        /** Associate the verified outcome idempotently with the original protected observation. */
        void acknowledge(UUID occurrence, long epoch);
        /** Route unresolved delivery to protected supervision without exporting report contents. */
        void escalate(UUID occurrence);
    }

    /** Bind a bounded authenticated mesh client to the destination checked by the host. */
    @FunctionalInterface
    public interface Mesh {
        /** Verify the returned epoch against the report and the same authenticated principal. */
        long report(String destination, ThemisIntegrityReport observation, SignedPassport credential) throws Exception;
    }

    private final String principal, node, deployment, destination;
    private final SoftwareComponentInstanceReference origin;
    private final Owner owner;
    private final Supplier<SignedPassport> credential;
    private final Mesh mesh;

    /** Establish the immutable deployment binding before opening the Themis processing gate. */
    public ProvisionedIntegrityHost(String principal, String node, String deployment, String destination,
            SoftwareComponentInstanceReference origin, Owner owner, Supplier<SignedPassport> credential, Mesh mesh) {
        this.principal = Objects.requireNonNull(principal);
        this.node = Objects.requireNonNull(node);
        this.deployment = Objects.requireNonNull(deployment);
        this.destination = Objects.requireNonNull(destination);
        if (principal.isBlank() || node.isBlank() || deployment.isBlank() || destination.isBlank())
            throw new IllegalArgumentException("Incomplete reporting assignment");
        this.origin = Objects.requireNonNull(origin);
        this.owner = Objects.requireNonNull(owner);
        this.credential = Objects.requireNonNull(credential);
        this.mesh = Objects.requireNonNull(mesh);
    }

    /** A new occurrence must already have qualified provenance before delivery custody is established. */
    @Override public ThemisIntegrityReport retain(UUID occurrence, String reason) {
        var original = owner.original(occurrence, reason);
        if (!original.occurrence().equals(occurrence) || !original.reason().equals(reason)
                || !origin.toCanonicalString().equals(original.origin().toCanonicalString())
                || !node.equals(original.node()) || !deployment.equals(original.deployment()))
            throw new SecurityException("Foreign integrity observation");
        return original;
    }

    /** Validate both new and reopened originals. A protected file alone supplies no operating permission. */
    private void require(ThemisIntegrityReport report, SignedPassport passport) {
        if (!principal.equals(passport.passport().identityId())
                || !retain(report.occurrence(), report.reason()).fields().equals(report.fields())
                || !owner.permitted(report, destination))
            throw new SecurityException("Unverified integrity assignment");
    }

    /** Resolve exactly once per attempt. */
    @Override public SignedPassport reporter(ThemisIntegrityReport report) {
        var passport = credential.get();
        require(report, passport);
        return passport;
    }

    /** Recheck local restrictions after Themis evaluation without renewing the selected credential. */
    @Override public long deliver(ThemisIntegrityReport report, SignedPassport passport) throws Exception {
        require(report, passport);
        return mesh.report(destination, report, passport);
    }

    /** The owner records durable handling alone. Operational release remains independent. */
    @Override public void handled(ThemisIntegrityReport report, long epoch) {
        owner.acknowledge(report.occurrence(), epoch);
    }

    /** Preserve attribution without publishing a diagnostic copy of the evidence. */
    @Override public void escalate(UUID occurrence) { owner.escalate(occurrence); }
}
