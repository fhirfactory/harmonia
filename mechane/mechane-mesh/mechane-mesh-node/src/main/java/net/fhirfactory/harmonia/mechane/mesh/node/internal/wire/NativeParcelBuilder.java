/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.wire;

import java.time.Duration;
import java.time.Instant;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Endpoint;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum;
import net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshParcel;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ComponentInstanceTopics;

import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.HEARTBEAT_CHALLENGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.HEARTBEAT_RESPONSE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.MESSAGE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.MESSAGE_RESPONSE;
import static net.fhirfactory.harmonia.model.core.messaging.mesh.MechaneMeshInteractionTypeEnum.RMI_RESPONSE;

/**
 * Centralises the version-one native bindings. Reply status lives in the envelope so an Integration
 * API's binary return value never needs a Mesh-specific wrapper.
 */
public final class NativeParcelBuilder {
    private NativeParcelBuilder() {}

    private static final Topic PARCEL = Topic.fromCanonicalName("Kind=Parcel");
    /** Functional invocation succeeded. */
    public static final Topic SUCCESS = Topic.fromCanonicalName("Result=SUCCESS");
    /** Functional invocation failed. */
    public static final Topic FAILURE = Topic.fromCanonicalName("Result=FAILURE");
    /** Heartbeat challenge and response marker. */
    public static final Topic PROBE = Topic.fromCanonicalName("Kind=Heartbeat");

    /**
     * Allocate a fresh parcel identity and absolute deadline before submission.
     * @param source originating endpoint
     * @param to destination endpoint
     * @param kind interaction category
     * @param operation dispatch Topic
     * @param type encoding Topic
     * @param data opaque bytes
     * @param window positive lifetime
     * @return immutable outgoing parcel
     */
    public static MechaneMeshParcel parcel(
            Topic source,
            Topic to,
            MechaneMeshInteractionTypeEnum kind,
            Topic operation,
            Topic type,
            byte[] data,
            Duration window) {
        var now = Instant.now();
        return new MechaneMeshParcel(
                1,
                ComponentInstanceTopics.create(PARCEL),
                null,
                source,
                to,
                null,
                null,
                kind,
                operation,
                now,
                now.plus(window),
                type,
                data);
    }

    /**
     * Spend only the original request’s remaining lifetime.
     * @param p received request
     * @param now response time
     * @param result return bytes or null on rejection
     * @return correlated response
     */
    public static MechaneMeshParcel reply(MechaneMeshParcel p, Instant now, byte[] result) {
        boolean probe = p.interactionType() == HEARTBEAT_CHALLENGE;
        var kind =
                probe
                        ? HEARTBEAT_RESPONSE
                        : p.interactionType() == MESSAGE ? MESSAGE_RESPONSE : RMI_RESPONSE;
        return new MechaneMeshParcel(
                1,
                ComponentInstanceTopics.create(PARCEL),
                p.parcelId(),
                p.targetId(),
                p.sourceId(),
                null,
                null,
                kind,
                p.interactionTopic(),
                now,
                p.expiryInstant(),
                probe ? PROBE : result == null ? FAILURE : SUCCESS,
                result == null ? new byte[0] : result);
    }

    /** Preserve plant Topic versions on the wire while advertising a self-addressed lease.
     * @param instance registered endpoint
     * @param role endpoint Role
     * @param settings current endpoint snapshot
     * @return an announcement without Bridge provenance */
    public static MechaneMeshParcel announcement(Topic instance, Topic role, Endpoint settings) {
        return parcel(instance, instance, MechaneMeshInteractionTypeEnum.ENDPOINT_ANNOUNCEMENT,
                role, settings.identity().plantRole(),
                settings.plantInstance().getCanonicalNameWithVersion().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                settings.lease());
    }
}
