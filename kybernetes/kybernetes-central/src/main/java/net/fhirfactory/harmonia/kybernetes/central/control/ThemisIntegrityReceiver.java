/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.control;

import java.time.Clock;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.fhirfactory.harmonia.kybernetes.api.domain.ThemisIntegrityReport;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesThemisAuthorizer;
import net.fhirfactory.harmonia.kybernetes.central.launch.KybernetesCentralConfiguration;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;

/**
 * Shared CP-Mesh enforcement for authoritative Themis repository observations.
 * Deployment binds each service principal to a named Themis Central and its
 * exact component instances. A reporting privilege never supplies that mapping.
 */
public final class ThemisIntegrityReceiver {
    /** Copy only immutable reporting parameters, excluding unrelated keys and database configuration. */
    public record Scope(String solutionName, String deploymentScope, java.util.Set<String> themisCentralIds,
                        Map<String,KybernetesCentralConfiguration.AgentProvisioning> agentProvisioning,
                        java.time.Duration maximumClockSkew, java.time.Duration lifetime) {
        /** Deployment cannot substitute new identities after activation. */
        public Scope {
            themisCentralIds = java.util.Set.copyOf(themisCentralIds);
            agentProvisioning = Map.copyOf(agentProvisioning);
            if (maximumClockSkew.isNegative() || lifetime.compareTo(maximumClockSkew) <= 0)
                throw new IllegalArgumentException("Invalid reporting scope times");
        }
    }
    private final Scope deployment;
    private final KybernetesThemisAuthorizer authority;
    private final KybernetesThemisControlSink controls;
    private final Clock clock;

    /** Bind this receiver to the locally provisioned deployment and writer. */
    public ThemisIntegrityReceiver(KybernetesCentralConfiguration deployment, KybernetesThemisAuthorizer authority,
                                   KybernetesThemisControlSink controls, Clock clock) {
        this(new Scope(deployment.engineSettings().solutionName(), deployment.deploymentScope(),
                deployment.themisCentralIds(), deployment.agentProvisioning(), deployment.engineSettings().maximumClockSkew(),
                deployment.engineSettings().maximumObservationLifetime().compareTo(deployment.maximumServiceEvidenceAge()) < 0
                    ? deployment.engineSettings().maximumObservationLifetime() : deployment.maximumServiceEvidenceAge()),
                authority, controls, clock);
    }

    /** Bind the same immutable scope in an embedded host. */
    public ThemisIntegrityReceiver(Scope deployment, KybernetesThemisAuthorizer authority,
                                   KybernetesThemisControlSink controls, Clock clock) {
        this.deployment = Objects.requireNonNull(deployment);
        this.authority = Objects.requireNonNull(authority);
        this.controls = Objects.requireNonNull(controls);
        this.clock = Objects.requireNonNull(clock);
    }

    /** Verify scope before entering persistence, after lock contention and before receipt release. */
    public Map<String,Object> receive(SignedPassport passport, ThemisIntegrityReport report) {
        String identity = passport.passport().identityId();
        var source = deployment.agentProvisioning().get(identity);
        if (source == null || !deployment.themisCentralIds().contains(report.node())
                || !source.componentId().equals(report.node())
                || !source.instances().stream().anyMatch(instance ->
                        instance.toCanonicalString().equals(report.origin().toCanonicalString()))
                || !deployment.solutionName().equals(report.origin().solutionName())
                || !deployment.deploymentScope().equals(report.deployment())) {
            throw new SecurityException("Unverified Themis reporter");
        }
        BooleanSupplier eligible = () -> authority.permits(passport, KybernetesOperation.THEMIS_INTEGRITY_REPORT)
                && report.current(clock.instant(), deployment.maximumClockSkew(), deployment.lifetime());
        if (!eligible.getAsBoolean()) throw new SecurityException("Themis report withheld");
        long epoch = controls.record(report.occurrence(), report.reason(), report.attribution(identity), eligible);
        if (!eligible.getAsBoolean()) throw new SecurityException("Themis receipt withheld");
        return report.receipt(identity, epoch);
    }
}
