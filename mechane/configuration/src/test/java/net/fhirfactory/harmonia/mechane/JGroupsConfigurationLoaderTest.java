/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.fhirfactory.harmonia.mechane;

import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.AUTHConfiguration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.FD_ALL3Configuration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.GMSConfiguration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.SYM_ENCRYPTConfiguration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.TCPConfiguration;
import net.fhirfactory.harmonia.model.configuration.mesh.jgroups.MechaneJGroupsConfigurationRecord.TCPPINGConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Verifies successful loading and rejection behavior for {@link JGroupsConfigurationLoader}.
 *
 * <p>Each test writes its XML input beneath a JUnit-managed temporary directory, keeping fixtures isolated and
 * allowing malformed, missing-file, and external-entity cases to be exercised without repository files.
 */
class JGroupsConfigurationLoaderTest {

    @TempDir
    Path tempDir;

    /** Checks namespaced XML, ignored protocols, entity decoding, and preservation of parsed configuration values. */
    @Test
    void loadsNamespacedStackAndPreservesAttributes() throws IOException {
        Path xmlFile = writeXml(validXml());

        MechaneJGroupsConfigurationRecord result = JGroupsConfigurationLoader.load(xmlFile);

        assertEquals(new MechaneJGroupsConfigurationRecord(
                new TCPConfiguration("node&zone", 7800, 2),
                new TCPPINGConfiguration(List.of("node-a[7800]", "node-b[7801]"), 3),
                new FD_ALL3Configuration(9000L, 3000L),
                new SYM_ENCRYPTConfiguration("store&one", "PKCS12", "s&<cret>\"value",
                        "s&<cret>\"value", "cluster-key", "AES/GCM"),
                new AUTHConfiguration("org.jgroups.auth.FixedMembershipToken"),
                new GMSConfiguration(5000L)), result);
    }

    /** Ensures malformed XML errors do not expose attribute contents or retain parser diagnostics as a cause. */
    @Test
    void rejectsMalformedXmlWithoutEchoingAttributeValues() {
        String secret = "do-not-echo-this-password";
        IOException exception = assertThrows(IOException.class,
                () -> JGroupsConfigurationLoader.load(writeXml("<config secret=\"" + secret + "\">")));

        assertFalse(exception.getMessage().contains(secret));
        assertNull(exception.getCause());
    }

    /** Ensures a configuration missing one supported protocol is rejected. */
    @Test
    void rejectsMissingProtocol() {
        String xml = validXml().replace("<FD_ALL3 timeout=\"9000\" interval=\"3000\" />", "");

        assertThrows(IOException.class, () -> JGroupsConfigurationLoader.load(writeXml(xml)));
    }

    /** Ensures a supported protocol cannot occur more than once. */
    @Test
    void rejectsDuplicateProtocol() {
        String xml = validXml().replace("</config>", "<TCP bind_addr=\"other\" bind_port=\"7802\" port_range=\"0\" /></config>");

        assertThrows(IOException.class, () -> JGroupsConfigurationLoader.load(writeXml(xml)));
    }

    /** Ensures required protocol attributes cannot be omitted. */
    @Test
    void rejectsMissingRequiredAttribute() {
        String xml = validXml().replace("interval=\"3000\"", "");

        assertThrows(IOException.class, () -> JGroupsConfigurationLoader.load(writeXml(xml)));
    }

    /** Ensures malformed numeric protocol attributes are rejected. */
    @Test
    void rejectsInvalidNumbers() {
        String xml = validXml().replace("bind_port=\"7800\"", "bind_port=\"not-a-number\"");

        assertThrows(IOException.class, () -> JGroupsConfigurationLoader.load(writeXml(xml)));
    }

    /** Ensures malformed TCPPING host and port entries are rejected. */
    @Test
    void rejectsInvalidHostEntries() {
        String xml = validXml().replace("node-a[7800], node-b[7801]", "node-a[7800], node-b[bad]");

        assertThrows(IOException.class, () -> JGroupsConfigurationLoader.load(writeXml(xml)));
    }

    /** Ensures an unreadable or nonexistent configuration path is reported as an I/O failure. */
    @Test
    void rejectsMissingFile() {
        assertThrows(IOException.class,
                () -> JGroupsConfigurationLoader.load(tempDir.resolve("missing.xml")));
    }

    /** Ensures a declared external entity is rejected without disclosing its contents. */
    @Test
    void rejectsExternalEntitiesWithoutEchoingTheEntityValue() throws IOException {
        Path entityFile = tempDir.resolve("external-entity.txt");
        Files.writeString(entityFile, "expanded-entity-value");
        String xml = """
                <!DOCTYPE config [<!ENTITY external SYSTEM "%s">]>
                """.formatted(entityFile.toUri()) + validXml().replace("node&amp;zone", "&external;");
        IOException exception = assertThrows(IOException.class,
                () -> JGroupsConfigurationLoader.load(writeXml(xml)));

        assertEquals("Unable to safely parse JGroups configuration XML", exception.getMessage());
        assertFalse(exception.getMessage().contains("expanded-entity-value"));
        assertNull(exception.getCause());
    }

    /** Writes a test fixture to the temporary XML path used by the loader. */
    private Path writeXml(String xml) throws IOException {
        Path path = tempDir.resolve("jgroups.xml");
        Files.writeString(path, xml);
        return path;
    }

    /** Returns the representative stack used as a baseline for success and mutation-based rejection cases. */
    private String validXml() {
        return """
                <config xmlns="urn:org:jgroups">
                  <TCP bind_addr="node&amp;zone" bind_port="7800" port_range="2" />
                  <TCPPING initial_hosts=" node-a[7800], node-b[7801] " port_range="3" />
                  <MERGE3 />
                  <FD_ALL3 timeout="9000" interval="3000" />
                  <SYM_ENCRYPT keystore_name="store&amp;one" keystore_type="PKCS12"
                              store_password="s&amp;&lt;cret&gt;&quot;value"
                              key_password="s&amp;&lt;cret&gt;&quot;value" alias="cluster-key"
                              sym_algorithm="AES/GCM" />
                  <pbcast.NAKACK2 />
                  <AUTH auth_class="org.jgroups.auth.FixedMembershipToken" />
                  <pbcast.GMS join_timeout="5000" />
                </config>
                """;
    }
}