/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.bridge.fixtures;

import java.util.Scanner;
import net.fhirfactory.harmonia.mechane.mesh.bridge.components.MeshRepeater;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Repeater;
import net.fhirfactory.harmonia.model.core.messaging.mesh.valuesets.MeshDomainEnum;
import net.fhirfactory.harmonia.model.core.naming.Topic;

import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.HOST;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.REGISTRY;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.ROUTER;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.identity;
import static net.fhirfactory.harmonia.mechane.mesh.node.components.MeshFixture.report;

/** Run the independent router process for the native participant tests. */
final class RepeaterFixture {
    /**
     * Serve registration counts until the driver closes input or requests shutdown.
     * @param args synthetic credential name and loopback port
     */
    public static void main(String[] args) {
        var input = new Scanner(System.in);
        var repeater =
                new MeshRepeater(
                        (k, n) ->
                                new MeshConfiguration(
                                        ROUTER, MeshDomainEnum.USER_SPACE_RMI.getId(),
                                        new Repeater(
                                                identity(args[0], true),
                                                HOST,
                                                Integer.parseInt(args[1]), 128)),
                        REGISTRY, MeshDomainEnum.USER_SPACE_RMI, Topic.fromCanonicalName("Name=Router"));
        repeater.initialise();
        repeater.start();
        report("ready");
        try {
            while (input.hasNextLine() && !input.nextLine().equals("stop")) report(repeater.clients());
        } finally {
            repeater.shutdown();
        }
    }
}
