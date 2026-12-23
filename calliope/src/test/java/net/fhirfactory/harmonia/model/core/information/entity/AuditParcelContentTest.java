/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationRepresentation;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Focused content and representation extension tests for KLEIO-REP-0001 and KLEIO-BYTES-0001. */
class AuditParcelContentTest {
    @Test
    @DisplayName("KLEIO-REP-0001.01 exposes the same validated representation values")
    void auditContentUsesTheCalliopeRepresentation() {
        var base = InformationFixtures.representation();
        byte[] payload = base.getContent().getData().orElseThrow();
        AuditParcelContent content = AuditParcelContent.of(base.getContainerMetadata(), base.getContentMetadata(),
                base.getContent(), AuditParcelContent.checksum(payload));

        assertEquals(base.getContainerMetadata(), content.getContainerMetadata());
        assertEquals(base.getContentMetadata(), content.getContentMetadata());
        assertEquals(base.getContent(), content.getContent());
    }

    @Test
    @DisplayName("KLEIO-REP-0001.02 and .04 constrain extension and preserve symmetric equality")
    void representationExtensionIsSealedAndBaseEqualityIsSymmetric() {
        InformationRepresentation base = InformationFixtures.representation();
        byte[] payload = base.getContent().getData().orElseThrow();
        AuditParcelContent audit = AuditParcelContent.of(base.getContainerMetadata(), base.getContentMetadata(),
                base.getContent(), AuditParcelContent.checksum(payload));

        assertTrue(InformationRepresentation.class.isSealed());
        assertEquals(1, InformationRepresentation.class.getPermittedSubclasses().length);
        assertEquals(AuditParcelContent.class, InformationRepresentation.class.getPermittedSubclasses()[0]);
        assertNotEquals(base, audit);
        assertNotEquals(audit, base);
    }

    @Test
    @DisplayName("KLEIO-REP-0001.03 preserves inherited validation")
    void invalidInheritedMetadataIsRejectedBeforeConstruction() {
        var base = InformationFixtures.representation();
        byte[] payload = base.getContent().getData().orElseThrow();

        InformationModelException failure = assertThrows(InformationModelException.class,
                () -> AuditParcelContent.of(null, base.getContentMetadata(), base.getContent(),
                        AuditParcelContent.checksum(payload)));

        assertEquals("representation.containerMetadata", failure.getField());
    }

    @Test
    @DisplayName("KLEIO-BYTES-0001.01 and .02 checksum the exact payload octets")
    void checksumUsesPayloadBytesWithoutTextReencoding() throws java.security.NoSuchAlgorithmException {
        byte[] bytes = {(byte) 0x41, (byte) 0xC3, (byte) 0xA9, (byte) 0x0A};
        String independentlyExpected = "sha-256:" + HexFormat.of().formatHex(
                java.security.MessageDigest.getInstance("SHA-256").digest(bytes));

        assertEquals(independentlyExpected, AuditParcelContent.checksum(bytes));
        assertNotEquals(AuditParcelContent.checksum(bytes), AuditParcelContent.checksum(new byte[] {0, (byte) 0xFF}));
    }

    @Test
    @DisplayName("KLEIO-BYTES-0001.04 and .05 exclude metadata and locator spelling")
    void checksumIsIndependentOfMetadataAndReferenceLocator() {
        String checksum = AuditParcelContent.checksum(new byte[] {0, (byte) 0xFF});
        var base = InformationFixtures.representation();
        var first = AuditParcelContent.of(base.getContainerMetadata(), base.getContentMetadata(),
                Content.reference(URI.create("urn:source:one")), checksum);
        var second = AuditParcelContent.of(base.getContainerMetadata(), base.getContentMetadata(),
                Content.reference(URI.create("urn:source:alias")), checksum);

        assertEquals(checksum, first.getAuditChecksum());
        assertEquals(checksum, second.getAuditChecksum());
        assertNotEquals(first, second, "the complete assertion still retains locator spelling");
    }

    @Test
    @DisplayName("KLEIO-BYTES-0001.06 follows the supplied encoding bytes, not source text")
    void checksumTracksActualEncoding() {
        String text = "Aé\n";
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        byte[] latin1 = text.getBytes(StandardCharsets.ISO_8859_1);

        assertNotEquals(AuditParcelContent.checksum(utf8), AuditParcelContent.checksum(latin1));
    }

    @Test
    @DisplayName("KLEIO-BYTES-0001.07 changes the checksum when one payload bit changes")
    void checksumChangesWithOnePayloadBit() {
        byte[] original = {0, (byte) 0xFF, (byte) 0x80, 0x41};
        byte[] changed = original.clone();
        changed[2] ^= 0x01;

        assertNotEquals(AuditParcelContent.checksum(original), AuditParcelContent.checksum(changed));
    }

    @Test
    @DisplayName("KLEIO-MODEL-0001.13 rejects absent or mismatched checksums without echoing payload")
    void missingOrIncorrectChecksumIsRejected() {
        var base = InformationFixtures.representation();
        InformationModelException missing = assertThrows(InformationModelException.class,
                () -> AuditParcelContent.of(base.getContainerMetadata(), base.getContentMetadata(),
                        base.getContent(), null));
        InformationModelException mismatch = assertThrows(InformationModelException.class,
                () -> AuditParcelContent.of(base.getContainerMetadata(), base.getContentMetadata(),
                        base.getContent(), AuditParcelContent.checksum(new byte[] {1})));

        assertEquals(InformationFailureCategory.MISSING_INPUT, missing.getCategory());
        assertEquals(InformationFailureCategory.INVALID_INPUT, mismatch.getCategory());
        assertTrue(missing.getMessage().contains("auditParcelContent.auditChecksum"));
    }
}