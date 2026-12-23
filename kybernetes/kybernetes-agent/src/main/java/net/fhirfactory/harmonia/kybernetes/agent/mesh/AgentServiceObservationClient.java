/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.mesh;

import java.io.IOException;
import net.fhirfactory.harmonia.kybernetes.api.domain.ComponentIdentity;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceMemberObservation;

/** Additional authenticated CP-Mesh operation used by configured functional-service observers. */
public interface AgentServiceObservationClient {
    /** Reports one bounded service-member assessment without carrying service payloads. */
    AgentUpdateResponse reportServiceObservation(ComponentIdentity identity, String componentId,
                                                 ServiceMemberObservation observation)
            throws IOException, InterruptedException;
}