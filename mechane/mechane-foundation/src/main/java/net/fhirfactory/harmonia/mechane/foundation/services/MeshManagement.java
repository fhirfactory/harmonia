/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

/** Mandatory local Mesh controller. ProcessingPlant sequences these calls. */
public interface MeshManagement {
    /** Resolve local configuration and register the controller and its constituents. */
    void initialise();
    /** Establish communications. Readiness is assessed independently. */
    void start();
    /** Quiesce transports for a subsequent restart with the same identities. */
    void stop();
    /** Release locally at stage seven and propagate any unconfirmed cleanup. */
    void shutdown();
}
