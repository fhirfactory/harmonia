/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.mesh.node.internal.security;

import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import net.fhirfactory.harmonia.mechane.mesh.node.internal.instrumentation.MeshEventCounter;
import net.fhirfactory.harmonia.model.configuration.MeshConfiguration.Identity;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import org.jgroups.util.TLS;

/** Server-side access to the native plant identity checks. Each listener owns its binding. */
public final class ListenerTransportTrust {
    private final PlantTrustManager trust;

    /**
     * Load and validate the local server credentials before binding a listener.
     * @param identity plant credentials and permitted adjacent roles
     * @param events component counters for handshake outcomes
     * @throws Exception if credential loading or server validation fails
     */
    public ListenerTransportTrust(Identity identity, MeshEventCounter.Recorder events) throws Exception {
        trust = new PlantTrustManager(identity, events, true);
    }

    /**
     * Recheck the local certificate at listener startup.
     * @throws CertificateException if the credential is outside its validity period
     */
    public void validateLocal() throws CertificateException {
        trust.validateLocal();
    }

    /** {@return fresh mutual TLS settings for the owning listener with client certificates required} */
    public TLS tls() {
        return trust.tls();
    }

    /**
     * Read the role from a peer certificate after chain validation.
     * @param certificate adjacent peer leaf certificate
     * @return the single URI subject alternative name
     * @throws CertificateException for invalid dates or missing or ambiguous role
     */
    public static String role(X509Certificate certificate) throws CertificateException {
        return PlantTrustManager.role(certificate);
    }

    /**
     * Format a role for comparison with the authenticated certificate.
     * @param role claimed plant role
     * @return expected ASCII URI
     * @throws IllegalArgumentException if the role cannot form a URI
     */
    public static String uri(Topic role) {
        return PlantTrustManager.uri(role);
    }
}
