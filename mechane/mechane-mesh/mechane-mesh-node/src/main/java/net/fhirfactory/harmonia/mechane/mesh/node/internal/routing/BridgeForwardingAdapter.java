/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.routing;

import java.time.Duration;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.wire.NativeParcelBuilder;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.jgroups.Address;

import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.ENDPOINT_ANNOUNCEMENT;

/**
 * Binds a forwarding endpoint to one controller domain. Its adapter can check claims and
 * submit parcels without acquiring the routing table, native channel or member addresses.
 * Individual observations can go stale between calls.
 */
public final class BridgeForwardingAdapter {
    /** Synchronous callbacks on the native receive path. The adapter owns session checks. */
    public interface Receiver {
        /**
         * Consider a parcel for delivery after native sender verification.
         * @param parcel incoming parcel whose destination still requires validation
         */
        void deliver(MechaneMeshParcel parcel);

        /**
         * Consider an announcement for acknowledgement after local route processing.
         * @param parcel announcement to match against a pending claim
         */
        void confirm(MechaneMeshParcel parcel);
    }

    private final DomainRoutingTable routes;
    private final Consumer<Receiver> install;
    private final BiConsumer<Address, MechaneMeshParcel> relay;

    /** Capture only the endpoint operations needed for bridging.
     * @param routes domain-local membership view
     * @param install callback binding for this endpoint
     * @param relay native submission with a nullable multicast destination */
    public BridgeForwardingAdapter(DomainRoutingTable routes,
                                   Consumer<Receiver> install, BiConsumer<Address, MechaneMeshParcel> relay) {
        this.routes = routes;
        this.install = install;
        this.relay = relay;
    }

    /**
     * Install the adapter on gateway start and detach on release.
     * @param receiver local handler for native callbacks, null to detach
     */
    public void bind(Receiver receiver) {
        install.accept(receiver);
    }

    /**
     * Check the delegated identity and time window without acquiring a route.
     * @param claim client announcement
     * @param lease configured maximum lifetime
     * @throws SecurityException if the delegated claim fails validation
     */
    public void validate(MechaneMeshParcel claim, Duration lease) {
        routes.validate(claim, lease, true);
    }

    /**
     * Check local observation independently of ownership conflicts.
     * @param claim enriched announcement
     * @return whether the unexpired table contains this claim
     */
    public boolean observed(MechaneMeshParcel claim) {
        return routes.observed(claim);
    }

    /** Build a controller assessment bound to one exact challenged lease.
     * @param claim verified client announcement
     * @param lease maximum control lifetime
     * @return control parcel before crossing enrichment */
    public MechaneMeshParcel eligibility(MechaneMeshParcel claim, Duration lease) {
        return NativeParcelBuilder.parcel(claim.sourceId(), claim.sourceId(), ENDPOINT_ANNOUNCEMENT,
                DomainRoutingTable.ELIGIBLE, claim.parcelId(), new byte[0], lease);
    }

    /** Check local acceptance of the exact proof after multicast.
     * @param proof observed control
     * @return true only for an eligible current claim */
    public boolean confirmed(MechaneMeshParcel proof) {
        return routes.confirmed(proof);
    }

    /**
     * Match the unique current route against both forwarding identities.
     * @param participant delegated endpoint instance
     * @param bridge native forwarding instance
     * @param websocket paired socket instance
     * @return false for missing, conflicting or differently owned routes
     */
    public boolean via(Topic participant, Topic bridge, Topic websocket) {
        return routes.via(participant, bridge, websocket);
    }

    /**
     * Resolve once before the adapter checks the source route. Use the returned sender
     * immediately for this destination only. Submission does not confirm delivery.
     * @param destination native endpoint instance
     * @return a sender bound to the observed member, or null without a unique native route
     */
    public Consumer<MechaneMeshParcel> nativeDestination(Topic destination) {
        var member = routes.nativeDestination(destination);
        return member == null ? null : parcel -> relay.accept(member, parcel);
    }

    /**
     * Submit an enriched announcement or withdrawal to the native group.
     * @param control delegated control parcel
     * @throws IllegalStateException if the channel is unavailable or the parcel has expired
     */
    public void announce(MechaneMeshParcel control) {
        relay.accept(null, control);
    }

    /**
     * Construct a withdrawal tied to the exact claim being released, before enrichment.
     * @param claim last participant announcement
     * @return a fresh control parcel referencing the claim identifier
     */
    public MechaneMeshParcel withdrawal(MechaneMeshParcel claim) {
        return new MechaneMeshParcel(claim.parcelVersion(),
                net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics.create(
                        Topic.fromCanonicalName("Kind=Parcel")),
                null, claim.sourceId(), claim.sourceId(), null, null, ENDPOINT_ANNOUNCEMENT,
                DomainRoutingTable.WITHDRAW, claim.sendInstant(), claim.expiryInstant(),
                claim.parcelId(), new byte[0]);
    }
}
