/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.synkrisis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** XML schema, semantic completeness and untrusted-document boundary tests. */
class TargetXmlCodecTest {
    private static final String NS = "urn:harmonia:kybernetes:operational-target-state:v1";
    private final TargetXmlCodec codec = new TargetXmlCodec();

    @Test
    @DisplayName("KYBERNETES-TARGET-0001.02 accepts declared requirements and dependencies")
    void decodesValidTarget() throws Exception {
        var target = codec.decode(xml("<requirement id=\"database-durability\" componentId=\"database\" minimumInstances=\"1\">"
                + "<capability>durability</capability></requirement>"
                + "<requirement id=\"ergon-process\" componentId=\"intermediary-ergon\" minimumInstances=\"1\">"
                + "<capability>process</capability><requires><dependency requirement=\"database-durability\"/>"
                + "</requires></requirement>"));

        assertEquals("harmonia", target.targetId());
        assertEquals("database-durability", target.requirements().get(1).dependsOn().iterator().next());
    }

    @Test
    @DisplayName("KYBERNETES-TARGET-0001.03 rejects an undeclared dependency")
    void rejectsUndeclaredDependency() {
        assertThrows(TargetDocumentValidationException.class, () -> codec.decode(xml(
                "<requirement id=\"gateway-admission\" componentId=\"gateway\" minimumInstances=\"1\">"
                        + "<capability>admission</capability><requires><dependency requirement=\"missing\"/>"
                        + "</requires></requirement>")));
    }

    @Test
    @DisplayName("KYBERNETES-PRIVACY-0001 rejects external entity declarations")
    void rejectsDoctypeAndExternalEntity() {
        String attack = "<!DOCTYPE operational-target-state [<!ENTITY x SYSTEM \"file:///etc/passwd\">]>"
                + "<operational-target-state xmlns=\"" + NS + "\" targetId=\"harmonia\">"
                + "<requirement id=\"gateway-admission\" componentId=\"gateway\" minimumInstances=\"1\">"
                + "<capability>&x;</capability></requirement></operational-target-state>";

        assertThrows(TargetDocumentValidationException.class,
                () -> codec.decode(attack.getBytes(StandardCharsets.UTF_8)));
    }

    private static byte[] xml(String components) {
        return ("<operational-target-state xmlns=\"" + NS + "\" targetId=\"harmonia\">"
                + components + "</operational-target-state>").getBytes(StandardCharsets.UTF_8);
    }
}