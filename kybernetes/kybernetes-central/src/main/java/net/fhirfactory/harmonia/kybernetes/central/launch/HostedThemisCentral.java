/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.launch;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Objects;
import javax.crypto.SecretKey;
import net.fhirfactory.harmonia.kleio.core.AuditPolicySession;
import net.fhirfactory.harmonia.kleio.core.transport.AuditProducerHost;
import net.fhirfactory.harmonia.kleio.core.transport.ProtectedAuditChannel;
import net.fhirfactory.harmonia.themis.central.control.ControlSignalSink;
import net.fhirfactory.harmonia.themis.central.control.ProcessingPermissionSource;
import net.fhirfactory.harmonia.themis.central.launch.CentralAssembly;
import net.fhirfactory.harmonia.themis.central.launch.CentralConfiguration;
import net.fhirfactory.harmonia.themis.central.launch.CentralRuntime;

/**
 * Starts a Themis Central inside an already participating host. The deployment
 * supplies the same authenticated local identity, operational gate and Satellite
 * for Bootstrap, normal management and audit. No services are discovered through
 * test descriptors. A hold is never cleared by receiving an audit confirmation.
 */
public final class HostedThemisCentral implements AutoCloseable {
    /** Deployment trust is established before startup. All dynamic decisions remain live. */
    public interface Deployment extends ThemisAuditCapture.Deployment, AuditProducerHost.Authority {
        /** Resolve the configured producer credential independently of any audited human. */
        AuditPolicySession capturePolicy();

        /** Current normal processing grant, readiness and operational restrictions. */
        boolean normal();

        /** Host-local lifecycle permission for essential work. */
        boolean essential();

        /** Check designation and local Satellite authorisation for this operation on every use. */
        boolean designated(ProcessingPermissionSource.EssentialOperation operation);

        /** Authenticated outbound Kybernetes control boundary. */
        ControlSignalSink control();
    }

    private final AuditProducerHost producer;
    private final CentralRuntime runtime;

    /** Join capture before Bootstrap. Unwind protected resources if either startup stage fails. */
    public HostedThemisCentral(CentralConfiguration configuration, Deployment host, ProtectedAuditChannel channel,
                               String group, Path privateDirectory, SecretKey key, Clock clock) throws Exception {
        var origin = Objects.requireNonNull(host.authenticatedOrigin(configuration.centralNodeId()));
        var permissions = ProcessingPermissionSource.scoped(host::normal, host::essential, host::designated);
        producer = new AuditProducerHost(origin, channel, group, host, clock, privateDirectory, key,
                Objects.requireNonNull(host.capturePolicy()));
        try {
            var bindings = ThemisAuditCapture.hosted(host, producer, permissions, host.control());
            runtime = CentralAssembly.startHosted(configuration, bindings);
        } catch (Exception failure) {
            try {
                producer.close();
            } catch (IOException shutdown) {
                failure.addSuppressed(shutdown);
            }
            throw failure;
        }
    }

    /** Access the ordinary governed Themis runtime after successful startup. */
    public CentralRuntime runtime() { return runtime; }

    /** Withdraw authority before the local audit boundary, preserving unresolved work for restart. */
    @Override public void close() throws IOException {
        try {
            runtime.close();
        } finally {
            producer.close();
        }
    }
}
