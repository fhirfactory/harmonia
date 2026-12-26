/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.messaging.mesh;

import net.fhirfactory.harmonia.model.core.naming.Topic;

import java.time.Instant;
import java.util.Arrays;
import java.util.Objects;

/**
 * Immutable machinery envelope. The payload remains opaque even for invocation replies.
 *
 * @param parcelVersion wire revision, currently one
 * @param parcelId fresh envelope identity
 * @param correlationId request identity for replies only
 * @param sourceId original endpoint
 * @param targetId intended endpoint
 * @param bridgeWebSocketId optional WebSocket crossing
 * @param bridgeJGroupsId corresponding cluster crossing
 * @param interactionType dispatch contract
 * @param interactionTopic registered operation
 * @param sendInstant UTC creation time
 * @param expiryInstant exclusive dispatch deadline
 * @param payloadType integration encoding
 * @param payload native bytes, copied on both boundaries
 */
public record MechaneMeshParcel(
        int parcelVersion,
        Topic parcelId,
        Topic correlationId,
        Topic sourceId,
        Topic targetId,
        Topic bridgeWebSocketId,
        Topic bridgeJGroupsId,
        MechaneMeshInteractionTypeEnum interactionType,
        Topic interactionTopic,
        Instant sendInstant,
        Instant expiryInstant,
        Topic payloadType,
        byte[] payload) {
    /**
     * Require complete identity, paired crossing metadata and a positive lifetime.
     *
     * @throws IllegalArgumentException for incompatible fields or unsupported revision
     * @throws NullPointerException for missing mandatory data
     */
    public MechaneMeshParcel {
        Objects.requireNonNull(parcelId);
        Objects.requireNonNull(sourceId);
        Objects.requireNonNull(targetId);
        Objects.requireNonNull(interactionTopic);
        Objects.requireNonNull(payloadType);
        if (parcelVersion != 1
                || !expiryInstant.isAfter(sendInstant)
                || (bridgeWebSocketId == null) != (bridgeJGroupsId == null)
                || interactionType.response() != (correlationId != null)
                || parcelId.equals(correlationId))
            throw new IllegalArgumentException("Inconsistent Mesh envelope");
        payload = payload.clone();
    }

    /** {@return private copy for the recipient} */
    @Override
    public byte[] payload() {
        return payload.clone();
    }

    /** Avoid rendering identifiers or functional data in diagnostics. */
    @Override
    public String toString() {
        return "MeshParcel[" + interactionType + "]";
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof MechaneMeshParcel p
                && parcelVersion == p.parcelVersion
                && Objects.equals(parcelId, p.parcelId)
                && Objects.equals(correlationId, p.correlationId)
                && Objects.equals(sourceId, p.sourceId)
                && Objects.equals(targetId, p.targetId)
                && Objects.equals(bridgeWebSocketId, p.bridgeWebSocketId)
                && Objects.equals(bridgeJGroupsId, p.bridgeJGroupsId)
                && Objects.equals(interactionType, p.interactionType)
                && Objects.equals(interactionTopic, p.interactionTopic)
                && Objects.equals(sendInstant, p.sendInstant)
                && Objects.equals(expiryInstant, p.expiryInstant)
                && Objects.equals(payloadType, p.payloadType)
                && Arrays.equals(payload, p.payload);
    }

    @Override
    public int hashCode() {
        return parcelId.hashCode();
    }
}
