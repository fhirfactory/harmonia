/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.information.entity.datatypes;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;

/**
 * Immutable captured payload metadata and bytes, with a SHA-256 checksum of the Content payload alone.
 *
 * <p>This is the sole permitted extension of {@link InformationRepresentation}. The inherited constituents
 * are validated and immutable; inline content is checked against the supplied checksum at construction. For
 * reference content, the caller must resolve and verify the exact historical bytes under its authority before
 * supplying their checksum. Constructing a reference does not prove its history; Increment 1 persistence rejects
 * references until that evidence is independently established. Locator text and metadata are never included in the
 * digest.</p>
 */
public final class AuditParcelContent extends InformationRepresentation {
    /** Prefix identifies the checksum algorithm and prevents unlabeled digests from being misread. */
    private static final String CHECKSUM_PREFIX = "sha-256:";
    /** SHA-256 hexadecimal length used by the canonical checksum parser. */
    private static final int SHA_256_HEX_LENGTH = 64;

    /** Digest of exact payload bytes only; metadata and reference spelling are deliberately excluded. */
    private final String auditChecksum;

    /** Validates the checksum syntax and, for inline bytes, verifies exact Content at construction. */
    private AuditParcelContent(ContainerMetadata containerMetadata, ContentMetadata contentMetadata, Content content,
                               String auditChecksum) {
        super(containerMetadata, contentMetadata, content);
        this.auditChecksum = validateChecksum(auditChecksum);
        content.getData().ifPresent(bytes -> {
            if (!this.auditChecksum.equals(checksum(bytes))) {
                throw InformationModelException.of(InformationFailureCategory.INVALID_INPUT,
                        "auditParcelContent.auditChecksum");
            }
        });
    }

    /**
     * Creates an audit content value and verifies the checksum when the payload is inline.
     *
     * @param containerMetadata validated container metadata
     * @param contentMetadata validated content metadata
     * @param content exact inline bytes or an opaque historical locator
     * @param auditChecksum canonical {@code sha-256:<64 lowercase hex digits>} digest of the payload bytes
     * @return an immutable audit content value
     * @throws InformationModelException for missing or invalid values, or a mismatched inline checksum
     */
    public static AuditParcelContent of(ContainerMetadata containerMetadata, ContentMetadata contentMetadata,
                                        Content content, String auditChecksum) {
        return new AuditParcelContent(containerMetadata, contentMetadata, content, auditChecksum);
    }

    /**
     * Computes the canonical checksum for exact Content payload bytes.
     *
     * @param payload payload bytes, never metadata or a locator
     * @return the SHA-256 digest prefixed by {@code sha-256:}
     * @throws InformationModelException when the payload is missing
     */
    public static String checksum(byte[] payload) {
        byte[] bytes = ModelChecks.required(payload, "auditParcelContent.payload");
        try {
            return CHECKSUM_PREFIX + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("The Java runtime does not provide SHA-256", unavailable);
        }
    }

    /**
     * Returns the checksum of the captured Content payload, excluding metadata and reference spelling.
     *
     * @return canonical SHA-256 checksum
     */
    public String getAuditChecksum() {
        return auditChecksum;
    }

    /** Rejects unsupported, malformed, uppercase or non-SHA-256 checksum spellings. */
    private static String validateChecksum(String checksum) {
        String value = ModelChecks.requiredText(checksum, "auditParcelContent.auditChecksum");
        if (value.length() != CHECKSUM_PREFIX.length() + SHA_256_HEX_LENGTH
                || !value.startsWith(CHECKSUM_PREFIX)
                || !value.substring(CHECKSUM_PREFIX.length()).matches("[0-9a-f]{64}")) {
            throw InformationModelException.of(InformationFailureCategory.INVALID_INPUT,
                    "auditParcelContent.auditChecksum");
        }
        return value;
    }

    /** Includes the payload-only digest while preserving the parent representation's constituent comparison. */
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof AuditParcelContent that
                && super.equals(other) && auditChecksum.equals(that.auditChecksum);
    }

    /** Keeps equality and hash semantics aligned with the immutable parent representation. */
    @Override
    public int hashCode() {
        return 31 * super.hashCode() + auditChecksum.hashCode();
    }

    /** Omits payload bytes, locator and digest from diagnostics. */
    @Override
    public String toString() {
        return "AuditParcelContent{carrier=" + (getContent().isInline() ? "inline" : "reference") + "}";
    }
}