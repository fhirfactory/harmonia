/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent;

import java.util.function.Consumer;
import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;

/**
 * Lifecycle of a non-authoritative Central state-change notification channel. Notifications are prompts to poll the
 * authoritative HTTPS state interface; they are not state replication or permission grants.
 */
public interface AgentStateChangeChannel extends AutoCloseable {
    /**
     * Starts notice delivery; receiving a notice triggers an HTTPS authority poll.
     *
     * @throws Exception if the underlying channel cannot be started
     */
    void start() throws Exception;

    /**
     * Binds protected SYSTEM_HALT and verified-clear directives to the local enforcement gate before reception starts.
     *
     * @param handler local control consumer; the transport is responsible for authenticating its Central source
     * @throws NullPointerException if {@code handler} is null
     */
    void setControlDirectiveHandler(Consumer<ControlDirective> handler);

    /** Releases channel resources; implementations should make repeated close calls harmless. */
    @Override
    void close();
}