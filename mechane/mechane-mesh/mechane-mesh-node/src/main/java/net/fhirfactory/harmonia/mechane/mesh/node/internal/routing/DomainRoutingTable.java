/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.routing;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.mechane.foundation.components.MechaneSoftwareComponent.ComponentCredential;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter.TransportEventEnum;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.configuration.MeshControllerConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshDiscoveryConfiguration;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.HeartbeatSnapshot;
import net.fhirfactory.harmonia.model.operations.HeartbeatStatusEnum;
import org.jgroups.Address;

import static java.nio.charset.StandardCharsets.UTF_8;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.ENDPOINT_ANNOUNCEMENT;
import static net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics.belongsTo;

/**
 * One controller-owned discovery view per channel. A member can own one native identity and
 * advertise many participants. The table monitor serialises view, lease, proof and conflict
 * updates. A returned address can become stale immediately. Only a fresh challenge can restore
 * delegated eligibility after a conflict. No route lookup changes configuration or chooses
 * the policy of another domain.
 */
public final class DomainRoutingTable {
    private record Key(Address member, Topic endpoint) {}

    // Retain proof only for its original lease, even while a renewal is in flight.
    private final Map<Key, MechaneMeshParcel> verified = new HashMap<>();
    private final Set<Key> challenged = new java.util.HashSet<>();
    // Suppress reordered advertisements through the last possible use of the claim.
    private final Map<Key, Instant> retired = new HashMap<>();
    static final Topic ELIGIBLE = Topic.fromCanonicalName("Action=Eligible");
    private final Map<Key, MechaneMeshParcel> routes = new HashMap<>();
    private final Map<Address, MechaneMeshParcel> nativeClaims = new HashMap<>();
    private final Map<Topic, Topic> affinity = new HashMap<>();
    private final Map<Topic, HeartbeatSnapshot> health = new HashMap<>();
    private final Supplier<MeshControllerConfiguration> configuration;
    private final BooleanSupplier active;
    private final Predicate<ComponentCredential> permits;
    private final MeshEventCounter.Recorder events;
    private Set<Address> members = Set.of();
    private ComponentCredential attached;
    static final Topic WITHDRAW = Topic.fromCanonicalName("Action=Withdraw");
    private final Topic domain;

    /**
     * Capture controller checks without exposing the controller or caching a stale policy.
     * @param domain assigned communications Topic
     * @param configuration current controller settings
     * @param active controller availability
     * @param permits registry and lifecycle check
     * @param events local observation writer
     */
    public DomainRoutingTable(Topic domain, Supplier<MeshControllerConfiguration> configuration,
                       BooleanSupplier active, Predicate<ComponentCredential> permits,
                       MeshEventCounter.Recorder events) {
        this.domain = domain;
        this.configuration = configuration;
        this.active = active;
        this.permits = permits;
        this.events = events.domain(domain);
    }

    private MeshDiscoveryConfiguration policy() {
        return configuration.get().policy(domain);
    }

    /**
     * Bind one locally authorised endpoint before transport startup.
     * @param credential endpoint proof
     * @param role configured endpoint function
     * @param e installed transport settings
     */
    public synchronized void attach(ComponentCredential credential, Topic role, Endpoint e) {
        if (attached != null
                || !permits.test(credential)
                || policy().delegated().contains(role)
                || !e.identity().plantRole().equals(policy().owners().get(role))
                || !belongsTo(e.identity().plantRole(), e.plantInstance()))
            throw new SecurityException("Invalid discovery binding");
        events.starting();
        attached = credential;
    }

    /**
     * Clear membership only for the attached endpoint.
     * @param credential departing endpoint proof
     */
    public synchronized void detach(ComponentCredential credential) {
        if (attached == credential) {
            attached = null;
            view(List.of());
            retired.clear();
        }
    }

    /**
     * Expire associations outside the current active membership.
     * @param addresses observed channel members
     */
    public synchronized void view(Collection<Address> addresses) {
        var next = active.getAsBoolean() ? Set.copyOf(addresses) : Set.<Address>of();
        if (!members.containsAll(next)) events.observe(TransportEventEnum.JOINED);
        if (!next.containsAll(members)) events.observe(TransportEventEnum.DEPARTED);
        members = next;
        expire();
        events.observe(TransportEventEnum.VIEW);
    }

    /**
     * Invalidate discovery and affinity on loss of all connections.
     */
    public synchronized void disconnected() {
        routes.forEach(this::retire);
        verified.clear();
        challenged.clear();
        routes.clear();
        nativeClaims.clear();
        affinity.clear();
        health.clear();
    }

    private void retire(Key key, MechaneMeshParcel claim) {
        if (claim.bridgeJGroupsId() != null)
            retired.merge(key, claim.sendInstant(), (a, b) -> a.isAfter(b) ? a : b);
    }

    /** A delegated lease can never outlive the advertising member's own eligibility. */
    private void expire() {
        var now = Instant.now();
        nativeClaims
                .entrySet()
                .removeIf(
                        e ->
                                !members.contains(e.getKey())
                                        || !now.isBefore(e.getValue().expiryInstant()));
        if (!retired.isEmpty()) {
            var oldest = now.minus(configuration.get().assessment().discovery());
            retired.values().removeIf(sent -> !sent.isAfter(oldest));
        }
        if (routes.entrySet()
                .removeIf(
                        e -> {
                            boolean remove = !nativeClaims.containsKey(e.getKey().member)
                                    || !now.isBefore(e.getValue().expiryInstant());
                            if (remove) retire(e.getKey(), e.getValue());
                            return remove;
                        }))
            events.observe(TransportEventEnum.LEASE_EXPIRED);
        // A conflict invalidates even an in-flight assessment. Losing the other
        // member cannot make an old proof valid again.
        challenged.removeIf(k -> !k.equals(unique(k.endpoint)));
        verified.entrySet().removeIf(e -> !now.isBefore(e.getValue().expiryInstant())
                || !e.getKey().equals(unique(e.getKey().endpoint)));
        affinity.values().removeIf(id -> eligible(id) == null);
        health.keySet().removeIf(id -> unique(id) == null);
    }

    /**
     * Count current unambiguous remote registrations, excluding local loopback and
     * negative Heartbeat observations. A route is evidence of advertised availability,
     * never proof of successful end-to-end dispatch.
     * @param role required endpoint Role
     * @param local local endpoint Instance
     * @return eligible remote registrations
     */
    public synchronized long reachable(Topic role, Topic local) {
        expire();
        return routes.values().stream()
                .filter(p -> role.equals(p.interactionTopic()) && !local.equals(p.sourceId()))
                .filter(p -> eligible(p.sourceId()) != null)
                .filter(p -> !health.containsKey(p.sourceId())
                        || health.get(p.sourceId()).status() == HeartbeatStatusEnum.VALID)
                .count();
    }

    private static Topic plant(MechaneMeshParcel p) {
        var bytes = p.payload();
        var plant = Topic.fromCanonicalNameWithVersion(new String(bytes, UTF_8));
        if (!Arrays.equals(bytes, plant.getCanonicalNameWithVersion().getBytes(UTF_8)))
            throw new SecurityException();
        return plant;
    }

    /**
     * Reject ambiguity for the endpoint and for a plant claiming multiple endpoints in this domain.
     */
    private Key unique(Topic id) {
        Key found = null;
        for (var key : routes.keySet()) {
            if (!key.endpoint.equals(id)) continue;
            if (found != null) return null;
            found = key;
        }
        if (found == null) return null;
        var claim = routes.get(found);
        if (ambiguous(claim)) return null;
        if (claim.bridgeJGroupsId() != null) {
            var bridge = nativeClaims.get(found.member);
            if (bridge == null
                    || !bridge.sourceId().equals(claim.bridgeJGroupsId())
                    || ambiguous(bridge)) return null;
        }
        return found;
    }

    private Key eligible(Topic id) {
        var key = unique(id);
        if (key == null || routes.get(key).bridgeJGroupsId() == null) return key;
        return verified.containsKey(key) ? key : null;
    }

    private boolean ambiguous(MechaneMeshParcel claim) {
        var owner = plant(claim);
        for (var p : routes.values())
            if (p != claim && (p.sourceId().equals(claim.sourceId()) || owner.equals(plant(p))))
                return true;
        return false;
    }

    /** Validate a participant's control body before accepting it from a TLS session or member. */
    void validate(MechaneMeshParcel p, Duration lease, boolean delegated) {
        var maximum = configuration.get().assessment().discovery();
        if (lease.compareTo(maximum) > 0) lease = maximum;
        if (p.interactionType() != ENDPOINT_ANNOUNCEMENT
                || !p.targetId().equals(p.sourceId())
                || !p.payloadType().equals(policy().owners().get(p.interactionTopic()))
                || policy().delegated().contains(p.interactionTopic()) != delegated
                || !belongsTo(p.interactionTopic(), p.sourceId())
                || !belongsTo(p.payloadType(), plant(p))
                || p.expiryInstant().isAfter(p.sendInstant().plus(lease))
                || p.sendInstant().isAfter(Instant.now().plus(lease))
                || !Instant.now().isBefore(p.expiryInstant()))
            throw new SecurityException("Invalid announcement");
    }

    /**
     * Verify native ownership and paired Bridge provenance before updating a claim.
     * @param address observed sender
     * @param p announcement or withdrawal
     * @param lease maximum accepted lifetime
     */
    public synchronized void announce(Address address, MechaneMeshParcel p, Duration lease) {
        expire();
        try {
            if (!active.getAsBoolean() || !members.contains(address)) throw new SecurityException();
            var key = new Key(address, p.sourceId());
            var old = routes.get(key);
            var member = nativeClaims.get(address);
            boolean delegated = p.bridgeJGroupsId() != null;
            if (delegated) {
                if (member == null || !member.sourceId().equals(p.bridgeJGroupsId()))
                    throw new SecurityException();
                var wsRole = policy().bridges().get(member.interactionTopic());
                if (wsRole == null || !belongsTo(wsRole, p.bridgeWebSocketId()))
                    throw new SecurityException();
                if (WITHDRAW.equals(p.interactionTopic()) || ELIGIBLE.equals(p.interactionTopic())) {
                    if (!Instant.now().isBefore(p.expiryInstant())
                            || p.expiryInstant().isAfter(p.sendInstant().plus(lease))
                            || p.sendInstant().isAfter(Instant.now().plus(lease))
                            || !p.targetId().equals(p.sourceId()) || p.payload().length != 0)
                        throw new SecurityException();
                    // Withdrawal carries the original claim window. Remember it even
                    // when delivery overtook the advertisement on another worker.
                    if (WITHDRAW.equals(p.interactionTopic())) retire(key, p);
                    if (old != null
                            && p.bridgeWebSocketId().equals(old.bridgeWebSocketId())
                            && p.payloadType().equals(old.parcelId())) {
                        if (ELIGIBLE.equals(p.interactionTopic())) {
                            if (key.equals(unique(p.sourceId())) && challenged.remove(key)) {
                                verified.put(key, old);
                                events.observe(TransportEventEnum.ELIGIBLE, p);
                            } else events.observe(TransportEventEnum.STALE_RESPONSE, p);
                            return;
                        }
                        retire(key, old);
                        routes.remove(key);
                        expire();
                        events.observe(TransportEventEnum.WITHDRAWN, p);
                    }
                    return;
                }
            }
            validate(p, lease, delegated);
            var prior = delegated ? retired.get(key) : null;
            if (prior != null && !p.sendInstant().isAfter(prior)) {
                events.observe(TransportEventEnum.STALE_CALLBACK, p);
                return;
            }
            if (!delegated && member != null && !member.sourceId().equals(p.sourceId()))
                throw new SecurityException();
            if (old != null) {
                if (!Objects.equals(old.bridgeWebSocketId(), p.bridgeWebSocketId())
                        || !plant(old).equals(plant(p))
                        || !old.interactionTopic().equals(p.interactionTopic()))
                    throw new SecurityException();
                if (!p.sendInstant().isAfter(old.sendInstant())) return;
            }
            if (!delegated) nativeClaims.put(address, p);
            routes.put(key, p);
            if (unique(p.sourceId()) == null) {
                expire();
                events.observe(TransportEventEnum.CONFLICT, p);
            } else {
                if (delegated) challenged.add(key);
                events.observe(TransportEventEnum.ANNOUNCED, p);
            }
        } catch (SecurityException | IllegalArgumentException denied) {
            events.observe(TransportEventEnum.IDENTITY_DENIED, p);
        } catch (RuntimeException failed) {
            events.observe(TransportEventEnum.DISPATCH_FAILED, p);
        }
    }

    synchronized boolean confirmed(MechaneMeshParcel proof) {
        expire();
        var key = eligible(proof.sourceId());
        return key != null && ELIGIBLE.equals(proof.interactionTopic())
                && proof.payloadType().equals(routes.get(key).parcelId())
                && verified.get(key) == routes.get(key);
    }

    synchronized boolean observed(MechaneMeshParcel p) {
        expire();
        return routes.containsValue(p);
    }

    /**
     * Resolve only a unique, live route.
     * @param id destination Instance
     * @return current member or null if unavailable
     */
    public synchronized Address address(Topic id) {
        expire();
        var k = eligible(id);
        return k == null ? null : k.member;
    }

    /**
     * Inspect a unique live association.
     * @param id endpoint Instance
     * @return claimed owning plant when known
     */
    public synchronized Optional<Topic> assertedPlant(Topic id) {
        expire();
        var k = eligible(id);
        return k == null ? Optional.empty() : Optional.of(plant(routes.get(k)));
    }

    /**
     * Check provenance against the current route, including for replies.
     * @param sender observed native sender
     * @param p received parcel
     * @return whether sender and crossing match the source
     */
    public synchronized boolean accepts(Address sender, MechaneMeshParcel p) {
        expire();
        var key = eligible(p.sourceId());
        if (key == null || !sender.equals(key.member)) return false;
        var claim = routes.get(key);
        return Objects.equals(claim.bridgeWebSocketId(), p.bridgeWebSocketId())
                && Objects.equals(claim.bridgeJGroupsId(), p.bridgeJGroupsId());
    }

    synchronized Address nativeDestination(Topic id) {
        expire();
        var key = eligible(id);
        return key == null || routes.get(key).bridgeJGroupsId() != null ? null : key.member;
    }

    synchronized boolean via(Topic id, Topic bridge, Topic websocket) {
        expire();
        var k = eligible(id);
        return k != null
                && bridge.equals(routes.get(k).bridgeJGroupsId())
                && websocket.equals(routes.get(k).bridgeWebSocketId());
    }

    /**
     * Prefer a previously contacted eligible endpoint.
     * @param role requested function
     * @return selected endpoint Instance
     * @throws NoSuchElementException if no eligible route exists
     */
    public synchronized Topic resolveEndpointInstance(Topic role) {
        expire();
        var preferred = affinity.get(role);
        if (preferred != null) return preferred;
        var candidates =
                routes.values().stream()
                        .filter(
                                c ->
                                        c.interactionTopic().equals(role)
                                                && eligible(c.sourceId()) != null)
                        .toList();
        if (candidates.isEmpty()) {
            events.observe(TransportEventEnum.UNRESOLVED);
            throw new NoSuchElementException("No eligible endpoint");
        }
        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size())).sourceId();
    }

    /**
     * Remember successful contact only while membership still matches.
     * @param member contacted peer
     * @param id endpoint Instance
     */
    public synchronized void contacted(Address member, Topic id) {
        if (member.equals(address(id)))
            affinity.put(routes.get(new Key(member, id)).interactionTopic(), id);
    }

    /**
     * Remove affinity following a communication failure.
     * @param id endpoint Instance
     */
    public synchronized void failed(Topic id) {
        affinity.values().removeIf(id::equals);
        events.observe(TransportEventEnum.CONTACT_FAILED);
    }

    /**
     * Keep a Heartbeat result only for a known peer.
     * @param id endpoint Instance
     * @param snapshot detached assessment
     */
    public synchronized void assess(Topic id, HeartbeatSnapshot snapshot) {
        if (address(id) != null) {
            health.put(id, snapshot);
            if (snapshot.status() != HeartbeatStatusEnum.VALID) failed(id);
        }
        events.heartbeat(snapshot.status());
    }

    /**
     * Read the assessment after expiring stale routes.
     * @param id endpoint Instance
     * @return latest retained Heartbeat assessment
     */
    public synchronized Optional<HeartbeatSnapshot> wellbeing(Topic id) {
        expire();
        return Optional.ofNullable(health.get(id));
    }
}
