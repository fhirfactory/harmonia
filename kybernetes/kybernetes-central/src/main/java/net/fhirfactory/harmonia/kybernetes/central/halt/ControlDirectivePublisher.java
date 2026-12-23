/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.halt;

import net.fhirfactory.harmonia.kybernetes.api.domain.ControlDirective;

/** Publishes a protected control directive over the existing control mesh. */
@FunctionalInterface
public interface ControlDirectivePublisher {
    /**
     * Sends one directive without introducing a durable alternate authority.
     *
     * @param directive protected control directive
     * @throws Exception if the existing mesh cannot publish the directive
     */
    void publish(ControlDirective directive) throws Exception;
}