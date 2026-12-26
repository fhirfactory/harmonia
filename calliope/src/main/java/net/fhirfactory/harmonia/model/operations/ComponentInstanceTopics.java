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
}
