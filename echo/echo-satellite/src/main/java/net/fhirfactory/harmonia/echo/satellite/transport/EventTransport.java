/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.satellite.transport;

import java.util.UUID;
import net.fhirfactory.harmonia.echo.api.delivery.ApplicationAcknowledgement;
import net.fhirfactory.harmonia.echo.api.event.LogEvent;
import net.fhirfactory.harmonia.echo.api.valuesets.DeliveryDomain;

/** Protected transport contract that reports application ACKs with the authenticated Central member identity. */
public interface EventTransport extends AutoCloseable {
    /** Starts both protected domain channels and installs the correlated acknowledgement callback. */
    void start(AcknowledgementListener listener);

    /** Sends one structured event on its selected protected delivery domain. */
    void send(DeliveryDomain domain, LogEvent event);

    /** Closes all transport channels without converting uncertain events into accepted results. */
    @Override
    void close();

    /** Callback from the transport after the remote member identity has been resolved from JGroups membership. */
    @FunctionalInterface
    interface AcknowledgementListener {
        /** Delivers the ACK, actual receiving domain and authenticated member identity without claiming database commit. */
        void onAcknowledgement(DeliveryDomain receivedOn, ApplicationAcknowledgement acknowledgement,
                              UUID authenticatedCentralNodeId);
    }
}