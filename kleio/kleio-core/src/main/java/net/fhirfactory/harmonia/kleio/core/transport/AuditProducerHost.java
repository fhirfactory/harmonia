/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core.transport;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Objects;
import java.util.UUID;
import javax.crypto.SecretKey;
import net.fhirfactory.harmonia.kleio.core.*;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.jgroups.Address;

/**
 * Production composition for one origin. The deployment supplies current local
 * security and operational evidence. Agent, protected pending work and transport
 * share the same host decisions, timing profile and lifecycle. Start after the
 * local authority sources and stop before withdrawing them.
 */
public final class AuditProducerHost implements AutoCloseable, JGroupsAuditExchange.Host {
    /** Resolve facts independently of the request, even on replay after a process restart. */
    public interface Authority extends AuditAgent.Host, AuditReconciliation.Host {
        /** Bind exact operation, revision and purpose to protected current local evidence. */
        Dispatch verify(AuditSatellite.Submission request);

        /** Choose a permitted live Central address. */
        Address destination();

        /** Re-evaluate the responder identity, scope and right to receive this receipt. */
        boolean accepts(UUID central, AuditSatellite.Submission request, byte[] binding);

        /** Notify the producer of a verified outcome without transferring any processing authority. */
        void confirmed(JGroupsAuditExchange.VerifiedReceipt receipt);
    }

    /** Both operation and facts are required at each protected dispatch boundary. */
    public record Dispatch(AuditOperation operation, AuditEnforcement.Facts facts) {
        /** Reject missing host facts before checking eligibility. */
        public Dispatch {
            Objects.requireNonNull(operation);
            Objects.requireNonNull(facts);
        }
    }

    private final AuditPolicySession policy;
    private final ProtectedAuditChannel channel;
    private final AuditSatellite satellite;
    private final Authority authority;
    private final AuditAgent agent;
    private volatile AuditReconciliation recovery;
    private volatile boolean closed;

    /** Take ownership of a configured sender channel. Failed startup must release all acquired resources. */
    public AuditProducerHost(SoftwareComponentInstanceReference origin, ProtectedAuditChannel channel,
                             String cluster, Authority authority, Clock clock, Path directory, SecretKey key,
                             AuditPolicySession policy) throws IOException {
        this.policy = Objects.requireNonNull(policy, "Registered local policy session required");
        this.authority = Objects.requireNonNull(authority);
        Objects.requireNonNull(clock);
        this.channel = Objects.requireNonNull(channel);
        AuditSatellite created = null;
        try {
            var exchange = new JGroupsAuditExchange(channel, cluster, this);
            created = new AuditSatellite(channel.timing.dispatch(), exchange);
            satellite = created;
            recovery = new AuditReconciliation(directory, key, channel.timing, clock, satellite, authority);
            agent = new AuditAgent(origin, authority, recovery, clock);
        } catch (RuntimeException | IOException failure) {
            if (created != null) created.close();
            channel.close();
            if (recovery != null) recovery.close();
            throw failure;
        }
    }

    /** Give the application its own Agent. Do not expose raw exchange or channel handles. */
    public AuditAgent agent() { return agent; }

    /** Trusted mandatory ports supply independently verified assignments before entering custody. */
    public AuditReconciliation custody() { return recovery; }

    /** Ordinary capture cannot exercise journal import rights. */
    @Override public byte[] authorisedBinding(AuditSatellite.Submission request) { return checked(request, false); }

    /** Require current positive import authority on each frame, including during partial outage. */
    @Override public byte[] authorisedImport(AuditSatellite.Submission request) { return checked(request, true); }

    /** Check the obligation independently of urgency and verify the exact protected host binding. */
    private byte[] checked(AuditSatellite.Submission request, boolean importing) {
        if (closed || request.journalImport() != importing || !authority.permitted(request)) {
            throw new SecurityException("Audit dispatch withheld");
        }
        var assignment = authority.verify(request);
        policy.verify(assignment.facts(), importing);
        if (request.operation() != null && !assignment.operation().equals(request.operation())) {
            throw new SecurityException("Audit operation changed");
        }
        return assignment.operation().binding();
    }

    /** A route is selected anew for each attempt. */
    @Override public Address destination() { return authority.destination(); }

    /** A signed receipt still needs current responder and destination verification. */
    @Override public boolean accepts(UUID central, AuditSatellite.Submission request, byte[] binding) {
        return !closed && authority.accepts(central, request, binding);
    }

    /** Preserve exact receipt verification even after volatile correlation is discarded. */
    @Override public AuditSatellite.Submission outstanding(UUID id) throws IOException {
        var current = recovery;
        return current == null ? null : current.outstanding(id);
    }

    /** Notify the owner separately from discharge of delivery custody. */
    @Override public void verified(JGroupsAuditExchange.VerifiedReceipt receipt) {
        if (!closed && recovery != null) {
            authority.confirmed(receipt);
            recovery.verified(receipt);
        }
    }

    /** Withhold new transmissions, drain bounded local work and leave all uncertain files intact. */
    @Override public void close() throws IOException {
        closed = true;
        try {
            recovery.close();
        } finally {
            satellite.close();
            channel.close();
        }
    }
}
