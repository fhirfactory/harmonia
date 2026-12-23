/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.model.core.operations.entity.datatypes;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ModelChecks;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.naming.NamingValidationException;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.validation.NamingLimits;

/**
 * Canonical lexical checks shared by operational references and role assembly.
 * Only the version-preserving Topic helpers are public for workflow validation;
 * reference grammar helpers remain package-scoped to this datatype package.
 */
public final class OperationalCanonical {
    private static final int UUID_LENGTH = 36;
    private static final int SOLUTION_LENGTH = 64;
    private static final int REVISION_LENGTH = 19;
    private static final Pattern SOLUTION = Pattern.compile("[A-Za-z][A-Za-z0-9._-]{0,63}");
    private static final Pattern REVISION = Pattern.compile("[1-9][0-9]{0,18}");

    // Each non-Topic character is ASCII. The Topic parser enforces the UTF-8 byte limit
    // after the fixed-format prefix and suffix have been separated.
    static final int COMPONENT_REFERENCE_LIMIT = NamingLimits.MAX_TOPIC_CANONICAL_UTF8_BYTES
            + SOLUTION_LENGTH + 1 + 1 + UUID_LENGTH;
    static final int IU_REFERENCE_LIMIT = NamingLimits.MAX_TOPIC_CANONICAL_UTF8_BYTES
            + 1 + UUID_LENGTH + 1 + REVISION_LENGTH;

    private OperationalCanonical() {
    }

    /**
     * Returns the complete versioned Topic spelling within the canonical UTF-8 byte limit.
     *
     * @param topic Topic to encode
     * @param field diagnostic field name, not a value from the Topic
     * @return canonical Topic text
     * @throws InformationModelException when the Topic is absent or exceeds the supported bound
     */
    public static String topicText(Topic topic, String field) {
        String text = ModelChecks.required(topic, field).getCanonicalNameWithVersion();
        if (text.getBytes(StandardCharsets.UTF_8).length > NamingLimits.MAX_TOPIC_CANONICAL_UTF8_BYTES) {
            throw invalid(field);
        }
        return text;
    }

    /**
     * Parses a bounded versioned Topic and rejects text that does not re-encode identically.
     *
     * @param text canonical Topic text
     * @param field diagnostic field name, not the supplied text
     * @return validated Topic preserving its complete entries and versions
     * @throws InformationModelException when text is absent, invalid or noncanonical
     */
    public static Topic parseTopic(String text, String field) {
        requireBounded(text, NamingLimits.MAX_TOPIC_CANONICAL_UTF8_BYTES, field);
        try {
            Topic topic = Topic.fromCanonicalNameWithVersion(text);
            requireExact(text, topic.getCanonicalNameWithVersion(), field);
            return topic;
        } catch (NamingValidationException ignored) {
            throw invalid(field);
        }
    }

    static void requireBounded(String value, int limit, String field) {
        if (ModelChecks.required(value, field).length() > limit) {
            throw invalid(field);
        }
    }

    static void requireSolution(String value, String field) {
        if (!SOLUTION.matcher(ModelChecks.required(value, field)).matches()) {
            throw invalid(field);
        }
    }

    static UUID parseUuid(String text, String field) {
        if (text.length() != UUID_LENGTH) {
            throw invalid(field);
        }
        UUID id;
        try {
            id = UUID.fromString(text);
        } catch (IllegalArgumentException ignored) {
            throw invalid(field);
        }
        requireExact(text, id.toString(), field);
        return id;
    }

    static long parseRevision(String text, String field) {
        if (!REVISION.matcher(text).matches()) {
            throw invalid(field);
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException ignored) {
            throw invalid(field);
        }
    }

    static void requireExact(String input, String canonical, String field) {
        if (!canonical.equals(input)) {
            throw invalid(field);
        }
    }

    static InformationModelException invalid(String field) {
        return InformationModelException.of(InformationFailureCategory.INVALID_INPUT, field);
    }
}
