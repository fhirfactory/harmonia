/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

import java.nio.file.Path;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/** Bootstrapped settings for one independently configured Mesh resource. */
public final class MeshConfiguration extends SoftwareComponentConfiguration {
    private final Topic domain;
    private final Settings settings;

    /**
     * Capture a complete immutable selection.
     *
     * @param role component function
     * @param domain communications identity
     * @param settings immutable transport selection, required
     */
    public MeshConfiguration(Topic role, Topic domain, Settings settings) {
        super(role);
        this.domain = MeshDomainEnum.fromId(domain).getId();
        this.settings = Objects.requireNonNull(settings);
        if (settings instanceof Endpoint) MeshDiscoveryConfiguration.requireEndpointRole(role);
    }

    /** {@return the allocated communications identity} */
    public Topic domain() { return domain; }

    /** {@return the resource budget and trust boundary} */
    public Settings settings() {
        return settings;
    }

    /**
     * Only references to externally managed secrets.
     *
     * @param plantRole local certificate entitlement
     * @param store single plant PKCS12
     * @param password plant store password file
     * @param authority PEM trust anchor
     * @param peers permitted adjacent plant roles
     */
    public record Identity(
            Topic plantRole, Path store, Path password, Path authority, Set<Topic> peers) {
        /** Fail closed without local or peer policy. */
        public Identity {
            Objects.requireNonNull(plantRole);
            Objects.requireNonNull(store);
            Objects.requireNonNull(password);
            Objects.requireNonNull(authority);
            peers = Set.copyOf(peers);
            if (peers.isEmpty()) throw new IllegalArgumentException("Missing peer policy");
        }
    }

    /**
     * Separate per-domain cluster credential.
     *
     * @param store RSA PKCS12 with alias mesh
     * @param password store password file
     * @param token shared admission value file
     */
    public record Admission(Path store, Path password, Path token) {
        /** All references are mandatory. */
        public Admission {
            Objects.requireNonNull(store);
            Objects.requireNonNull(password);
            Objects.requireNonNull(token);
        }
    }

    /** Settings for a native participant or router. */
    public sealed interface Settings permits Endpoint, Repeater, Gateway {}

    /**
     * One router per bind address and port.
     *
     * @param identity server trust policy
     * @param bind local host
     * @param connections maximum connected clients
     * @param port dedicated listening port
     */
    public record Repeater(Identity identity, String bind, int port, int connections) implements Settings {
        /** Reject unusable listener addresses. */
        public Repeater {
            Objects.requireNonNull(identity);
            if (connections < 1 || bind.isBlank() || port < 1 || port > 65535)
                throw new IllegalArgumentException("Invalid router address");
        }
    }

    /**
     * One native communications domain.
     *
     * @param identity plant transport credential
     * @param admission domain membership credential
     * @param bind local host
     * @param cluster JGroups group name
     * @param routers stock host[port] entries
     * @param plantInstance local runtime identity
     * @param timeout default request window
     * @param lifetime independent notification lifetime
     * @param limits independent heartbeat, transport and capacity budgets
     * @param lease duration of a discovery announcement
     */
    public record Endpoint(
            Identity identity,
            Admission admission,
            String bind,
            String cluster,
            List<String> routers,
            Topic plantInstance,
            Duration timeout,
            Duration lifetime,
            Duration lease, MeshLimits.Native limits)
            implements Settings {
        /** Copy the router set and validate all budgets before opening sockets. */
        public Endpoint {
            Objects.requireNonNull(identity);
            Objects.requireNonNull(limits);
            Objects.requireNonNull(admission);
            Objects.requireNonNull(plantInstance);
            routers = List.copyOf(routers);
            if (bind.isBlank()
                    || cluster.isBlank()
                    || routers.isEmpty()
                    || routers.stream().anyMatch(String::isBlank)
                    || new HashSet<>(routers).size() != routers.size())
                throw new IllegalArgumentException("Invalid domain");
            for (var d : List.of(timeout, lifetime, lease))
                if (d.toNanos() <= 0) throw new IllegalArgumentException("Invalid lifetime");
        }
    }

    /** TLS termination and admission policy for one domain.
     * @param identity listener trust boundary
     * @param bind local listener host
     * @param port WSS port
     * @param lease maximum accepted announcement lifetime
     * @param limits independent connection and framing budgets
     */
    public record Gateway(Identity identity, String bind, int port, Duration lease,
                          MeshLimits.Web limits) implements Settings {
        /** Reject invalid budgets before opening a listener. */
        public Gateway {
            Objects.requireNonNull(identity);
            Objects.requireNonNull(limits);
            if (bind.isBlank() || port < 1 || port > 65535 || lease.toNanos() <= 0) {
                throw new IllegalArgumentException("Invalid gateway");
            }
        }
    }
}
