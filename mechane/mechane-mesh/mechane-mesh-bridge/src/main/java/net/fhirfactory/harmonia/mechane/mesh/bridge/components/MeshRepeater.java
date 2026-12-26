/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.components;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent;
import net.fhirfactory.harmonia.mechane.foundation.services.ComponentRegistry;
import net.fhirfactory.harmonia.mechane.foundation.services.ConfigurationServer;
import net.fhirfactory.harmonia.mechane.foundation.valuesets.LifecycleStateEnum;
import net.fhirfactory.harmonia.mechane.mesh.bridge.services.RouterPort;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.security.ListenerTransportTrust;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Repeater;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.OperationalState;
import net.fhirfactory.harmonia.model.operations.OperationalStatusEnum;
import org.jgroups.blocks.cs.Connection;
import org.jgroups.stack.GossipRouter;
import org.jgroups.util.Util;

/**
 * Owns one stock blocking TLS router. Each configured instance has independent sockets and
 * lifecycle.
 */
public class MeshRepeater extends MechaneSoftwareComponent<MeshConfiguration> implements RouterPort {
    private final Topic domain;
    private final Topic name;

    private final MeshEventCounter.Recorder recorder = new MeshEventCounter.Recorder();

    /**
     * Construct from existing Foundation bindings. Lifecycle activation remains explicit.
     *
     * @param server bootstrapped local settings
     * @param domain assigned communications slot
     * @param name local bootstrap Name
     * @param registry local topology authority
     */
    public MeshRepeater(ConfigurationServer<MeshConfiguration> server, ComponentRegistry registry,
                        MeshDomainEnum domain, Topic name) {
        super(server, registry);
        this.domain = domain.getId();
        this.name = Objects.requireNonNull(name);
    }

    /** {@return local disclosure-safe counters} */
    public MeshEventCounter events() {
        return recorder.events();
    }

    /** Select the configured component kind. */
    @Override
    protected Topic specifyComponentConcept() {
        return Topic.fromCanonicalName("Concept=MeshRepeater");
    }

    /** Each supplied lookup is scoped to a single component. */
    @Override
    protected Optional<Topic> specifyComponentName() {
        return Optional.of(name);
    }

    private volatile GossipRouter router;
    private ListenerTransportTrust trust;

    /** Validate the local certificate before binding the listener. */
    @Override
    protected void applyConfiguration(MeshConfiguration c) {
        if (!domain.equals(c.domain()) || !(c.settings() instanceof Repeater)) {
            throw new IllegalArgumentException("Incorrect router allocation");
        }
        try {
            if (trust != null) {
                if (!((Repeater) getConfiguration().settings())
                        .identity()
                        .equals(((Repeater) c.settings()).identity()))
                    throw new IllegalArgumentException("Plant restart required");
                return;
            }
            trust = new ListenerTransportTrust(((Repeater) c.settings()).identity(), recorder);
        } catch (Exception invalid) {
            throw new IllegalStateException("Invalid router credential", invalid);
        }
    }

    /** Allocate no open sockets during bootstrap. */
    @Override
    protected void initialiseComponent() {
        recorder.identify(getComponentInstance(), domain);
        recorder.observe(TransportEventEnum.INITIALISED);
    }

    /** Disable the separate diagnostics socket before accepting any clients. */
    @Override
    protected void startComponent() {
        recorder.starting();
        var c = (Repeater) getConfiguration().settings();
        try {
            trust.validateLocal();
            router =
                    new LimitedRouter(c, recorder.snapshot())
                            .useNio(false)
                            .jmx(false)
                            .emitSuspectEvents(false)
                            .tls(trust.tls());
            router.diagHandler().setEnabled(false);
            router.start();
            if (!listening()) throw new IllegalStateException("Router unavailable");
            recorder.observe(TransportEventEnum.LISTENING);
            setOperationalState(new OperationalState(OperationalStatusEnum.OPERATIONAL));
        } catch (Exception failure) {
            recorder.observe(TransportEventEnum.START_FAILED);
            var problem = new IllegalStateException("Router start failed", failure);
            try {
                release();
            } catch (RuntimeException | Error cleanup) {
                problem.addSuppressed(cleanup);
            }
            throw problem;
        }
    }

    /** {@return current router registrations, zero when stopped} */
    public int clients() {
        var current = router;
        return current == null ? 0 : current.numRegisteredClients();
    }

    /** Publish observed listener loss on the caller's assessment path, outside transport callbacks. */
    @Override
    public OperationalState reassess() {
        if (getLifecycleState() == LifecycleStateEnum.STARTED) {
            var status = listening() ? OperationalStatusEnum.OPERATIONAL : OperationalStatusEnum.FAILED;
            if (getOperationalState().status() != status) setOperationalState(new OperationalState(status));
        }
        return getOperationalState();
    }

    @Override
    public boolean listening() {
        var current = router;
        return current instanceof LimitedRouter local && local.listening();
    }

    private void release() {
        if (router != null) {
            try {
                router.stop();
                if (router.running()) throw new IllegalStateException("Router release unconfirmed");
            } catch (RuntimeException | Error failure) {
                recorder.observe(TransportEventEnum.RELEASE_FAILED);
                throw failure;
            }
            router = null;
            recorder.observe(TransportEventEnum.CLOSED);
        }
    }

    /** Close connections synchronously for restart. */
    @Override
    protected void stopComponent() {
        release();
        setOperationalState(new OperationalState(OperationalStatusEnum.STOPPED));
    }

    /** Release partially allocated router resources without remote dependencies. */
    @Override
    protected void shutdownComponent() {
        release();
        trust = null;
    }

    /** Cap concurrent connections through the stock router listener callbacks. */
    private static final class LimitedRouter extends GossipRouter {
        private final int limit;
        private final Set<Connection> clients = ConcurrentHashMap.newKeySet();

        private final MeshEventCounter.Recorder events;

        LimitedRouter(Repeater settings, MeshEventCounter.Recorder events) throws Exception {
            super(settings.bind(), settings.port());
            this.events = events;
            limit = settings.connections();
        }

        /** Both the router and the underlying blocking server must be active. */
        boolean listening() {
            return running() && server != null && server.running();
        }

        @Override
        public void connectionEstablished(Connection connection) {
            boolean admitted;
            synchronized (clients) {
                admitted = clients.size() < limit && clients.add(connection);
            }
            if (admitted) super.connectionEstablished(connection);
            else {
                events.observe(TransportEventEnum.CAPACITY_REJECTED);
                Util.close(connection);
            }
        }

        @Override
        public void connectionClosed(Connection connection) {
            clients.remove(connection);
            super.connectionClosed(connection);
        }
    }
}
