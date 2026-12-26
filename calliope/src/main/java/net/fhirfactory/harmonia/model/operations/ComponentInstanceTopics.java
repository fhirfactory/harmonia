/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.operations;

import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicBuilder;
import net.fhirfactory.harmonia.model.core.naming.TopicEntry;
import net.fhirfactory.harmonia.model.core.naming.NamingValidationException;

/** Builds component Instance Topics without changing the grammar of unrelated Topics. */
public final class ComponentInstanceTopics {
    private ComponentInstanceTopics() {}

    /**
     * Extends a Role with a fresh Instance entry.
     * @param role complete version-preserving prefix
     * @return new Instance Topic without deployment context
     * @throws NullPointerException if role is null
     * @throws NamingValidationException if the path exceeds Topic limits
     */
    public static Topic create(Topic role) {
        return create(role, null, null, null, null);
    }

    /**
     * Appends present context in parameter order, then a random UUID in network byte
     * order encoded as 22 URL-safe Base64 characters without padding. Null omits an
     * entry. Supplied values follow the normal Topic validation rules.
     * @param role complete version-preserving prefix
     * @param site optional site identifier
     * @param node optional node identifier
     * @param platform optional platform identifier
     * @param pod optional pod identifier
     * @return fresh Instance Topic
     * @throws NullPointerException if role is null
     * @throws NamingValidationException on invalid context or excessive depth
     */
    public static Topic create(Topic role, String site, String node, String platform, String pod) {
        TopicBuilder builder = Topic.builder();
        for (TopicEntry entry : Objects.requireNonNull(role, "role").getEntries()) {
            builder.addEntry(entry.getQualifier(), entry.getValue(), entry.getVersion().orElse(null));
        }
        if (site != null) builder.addEntry("Site", site);
        if (node != null) builder.addEntry("Node", node);
        if (platform != null) builder.addEntry("Platform", platform);
        if (pod != null) builder.addEntry("Pod", pod);
        UUID id = UUID.randomUUID();
        byte[] bytes = ByteBuffer.allocate(16)
                .putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits()).array();
        return builder.addEntry("Instance", Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)).build();
    }

    /**
     * Check an Instance received from another participant. Compare Role identity
     * with Topic semantics and admit each unversioned context at most once in
     * construction order. Reject non-canonical padding bits in the UUID.
     * @param role claimed owning Role
     * @param instance received identity
     * @return whether this is a supported instance of the supplied Role
     */
    public static boolean belongsTo(Topic role, Topic instance) {
        if (role == null || instance == null) return false;
        var path = instance.getEntries();
        int depth = role.getEntries().size();
        if (!role.isAncestorOf(instance)) return false;
        var contexts = java.util.List.of("Site", "Node", "Platform", "Pod");
        int previous = -1;
        for (int index = depth; index < path.size() - 1; index++) {
            var entry = path.get(index);
            int position = contexts.indexOf(entry.getQualifier());
            if (position <= previous || entry.getVersion().isPresent()) return false;
            previous = position;
        }
        var last = path.getLast();
        return last.getQualifier().equals("Instance") && last.getVersion().isEmpty()
                && last.getValue().matches("[A-Za-z0-9_-]{21}[AQgw]");
    }
}
