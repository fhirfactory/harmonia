/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.core.operational;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Pattern;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationModelException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ModelChecks;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.InformationFailureCategory;
import net.fhirfactory.harmonia.model.core.naming.NamingValidationException;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.validation.NamingLimits;

/** Lexical checks shared by the operational reference and role codecs. */
final class OperationalCanonical {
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

    static String topicText(Topic topic, String field) {
        String text = ModelChecks.required(topic, field).getCanonicalNameWithVersion();
        if (text.getBytes(StandardCharsets.UTF_8).length > NamingLimits.MAX_TOPIC_CANONICAL_UTF8_BYTES) {
            throw invalid(field);
        }
        return text;
    }

    static Topic parseTopic(String text, String field) {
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
