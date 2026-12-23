/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.repository.factory;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import net.fhirfactory.harmonia.model.core.naming.TopicMask;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationConcern;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationPrivilege;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.RoleRetrievalScope;
import net.fhirfactory.harmonia.model.core.security.policy.SecurityContext;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.LocationBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.datatypes.TemporalBoundary;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.BoundaryKind;
import net.fhirfactory.harmonia.model.core.security.repository.NamedPolicy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * Deterministic canonical codec between complete Calliope policy repository values and their signed JSON form.
 * It uses exact object schemas and typed vocabulary values, preserving explicit boundary kinds and Role/profile
 * separation. Decoding establishes representation only; {@link PolicyValidator} must still validate references,
 * graph structure and executable policy semantics before content is activated or signed.
 */
public final class PolicyRepositoryCodec {
    private static final String[] ROOT_KEYS = {"policies", "profileItems", "profiles", "roles", "softwareRelease"};
    private static final String[] SCOPED_ROOT_KEYS = {
        "policies", "profileItems", "profiles", "roleRetrievalScopes", "roles", "softwareRelease"
    };
    private final CanonicalJsonCodec json;

    /**
     * Installs the canonical JSON codec used for every repository representation.
     *
     * @param json bounded canonical JSON codec
     * @throws NullPointerException if json is {@code null}
     */
    public PolicyRepositoryCodec(CanonicalJsonCodec json) {
        this.json = Objects.requireNonNull(json, "json");
    }

    /**
     * Projects all repository maps and nested policy values into one canonical UTF-8 representation.
     *
     * @param content complete repository content to serialize
     * @return canonical bytes suitable for digesting and snapshot signing
     * @throws NullPointerException if content is {@code null}
     * @throws IllegalArgumentException if a model value cannot be represented by the supported JSON schema
     */
    public byte[] encode(PolicyRepositoryContent content) {
        Objects.requireNonNull(content, "content");
        Map<String, Object> root = object(
                "softwareRelease", content.softwareRelease(),
                "policies", encodeMap(content.policies(), this::encodePolicy),
                "profileItems", encodeMap(content.profileItems(), this::encodeItem),
                "profiles", encodeMap(content.profiles(), this::encodeProfile),
                "roles", encodeMap(content.roles(), this::encodeProfile));
        if (!content.roleRetrievalScopes().isEmpty()) {
            root.put("roleRetrievalScopes", encodeMap(content.roleRetrievalScopes(), this::encodeRetrievalScope));
        }
        return json.encode(root);
    }

    /**
     * Decodes only canonical bytes with the exact repository and nested-object fields expected by this codec.
     * Semantic repository checks remain separate so representation parsing cannot imply policy validity.
     *
     * @param canonicalContent canonical UTF-8 bytes previously produced from repository content
     * @return reconstructed Calliope model values with immutable collection snapshots
     * @throws IllegalArgumentException if the bytes are non-canonical, malformed, incomplete or contain unknown fields
     */
    public PolicyRepositoryContent decode(byte[] canonicalContent) {
        Map<String, Object> root = asObject(json.decodeCanonical(canonicalContent));
        if (root.containsKey("roleRetrievalScopes")) {
            requireKeys(root, SCOPED_ROOT_KEYS);
            if (asObject(root.get("roleRetrievalScopes")).isEmpty()) {
                throw new IllegalArgumentException("role retrieval scope section must not be empty");
            }
        } else {
            requireKeys(root, ROOT_KEYS);
        }
        return new PolicyRepositoryContent(
                asText(root.get("softwareRelease")),
                decodeMap(root.get("policies"), this::decodePolicy),
                decodeMap(root.get("profileItems"), this::decodeItem),
                decodeMap(root.get("profiles"), this::decodeProfile),
                decodeMap(root.get("roles"), this::decodeRole),
                root.containsKey("roleRetrievalScopes")
                        ? decodeMap(root.get("roleRetrievalScopes"), this::decodeRetrievalScope)
                        : Map.of());
    }

    /**
     * Computes the revision digest from the exact canonical byte projection, not map iteration order or object identity.
     *
     * @param content complete repository content to digest
     * @return lowercase 64-character SHA-256 hexadecimal digest
     * @throws IllegalStateException if SHA-256 is unavailable from the required JDK provider
     */
    public String sha256(PolicyRepositoryContent content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(encode(content)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("required JDK SHA-256 implementation is unavailable", impossible);
        }
    }

    private Map<String, Object> encodePolicy(NamedPolicy policy) {
        return object("id", policy.id(), "name", policy.name());
    }

    private NamedPolicy decodePolicy(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "id", "name");
        return new NamedPolicy(asText(fields.get("id")), asText(fields.get("name")));
    }

    private Map<String, Object> encodeItem(AuthorisationProfileItem item) {
        var fields = object("id", item.id(), "name", item.name(), "strategy", item.strategy().name(),
                "securityConcerns", item.securityConcerns().stream().map(this::encodeConcern).toList(),
                "grantedPrivileges", item.grantedPrivileges().stream().map(this::encodeContext).toList());
        // Omitting the new field for legacy items preserves their signed representation.
        if (!item.interactionContexts().isEmpty()) {
            fields.put("interactionContexts", item.interactionContexts());
        }
        return fields;
    }

    private AuthorisationProfileItem decodeItem(Object value) {
        Map<String, Object> fields = asObject(value);
        List<String> contexts = List.of();
        if (fields.containsKey("interactionContexts")) {
            requireKeys(fields, "id", "name", "strategy", "securityConcerns", "grantedPrivileges", "interactionContexts");
            contexts = asTextList(fields.get("interactionContexts"));
            if (contexts.isEmpty()) {
                throw new IllegalArgumentException("Empty explicit context restriction");
            }
        } else {
            requireKeys(fields, "id", "name", "strategy", "securityConcerns", "grantedPrivileges");
        }
        AuthorisationProfileItemAdjudicationStrategy strategy;
        try {
            strategy = AuthorisationProfileItemAdjudicationStrategy.valueOf(asText(fields.get("strategy")));
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("unknown profile-item strategy");
        }
        List<AuthorisationConcern> concerns = asList(fields.get("securityConcerns"))
                .stream().map(this::decodeConcern).toList();
        List<AuthorisationPrivilege> privileges = asList(fields.get("grantedPrivileges"))
                .stream().map(this::decodePrivilege).toList();
        return new AuthorisationProfileItem(asText(fields.get("id")), asText(fields.get("name")),
                concerns, privileges, strategy, contexts);
    }

    private Map<String, Object> encodeConcern(AuthorisationConcern concern) {
        Map<String, Object> fields = encodeContextFields(concern);
        fields.put("supportedSecurityRequirements", encodeMasks(concern.supportedSecurityRequirements()));
        return fields;
    }

    private AuthorisationConcern decodeConcern(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "informationEnvelope", "functionEnvelope", "temporalEnvelope", "locationEnvelope",
                "supportedSecurityRequirements");
        return new AuthorisationConcern(decodeMasks(fields.get("informationEnvelope")),
                decodeMasks(fields.get("functionEnvelope")), decodeTemporal(fields.get("temporalEnvelope")),
                decodeLocation(fields.get("locationEnvelope")),
                decodeMasks(fields.get("supportedSecurityRequirements")));
    }

    private Map<String, Object> encodeContext(SecurityContext context) {
        return encodeContextFields(context);
    }

    private Map<String, Object> encodeContextFields(SecurityContext context) {
        return object("informationEnvelope", encodeMasks(context.informationEnvelope()),
                "functionEnvelope", encodeMasks(context.functionEnvelope()),
                "temporalEnvelope", encodeTemporal(context.temporalEnvelope()),
                "locationEnvelope", encodeLocation(context.locationEnvelope()));
    }

    private AuthorisationPrivilege decodePrivilege(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "informationEnvelope", "functionEnvelope", "temporalEnvelope", "locationEnvelope");
        return new AuthorisationPrivilege(decodeMasks(fields.get("informationEnvelope")),
                decodeMasks(fields.get("functionEnvelope")), decodeTemporal(fields.get("temporalEnvelope")),
                decodeLocation(fields.get("locationEnvelope")));
    }

    private Object encodeTemporal(TemporalBoundary boundary) {
        return object("kind", boundary.kind().name(), "opaqueDefinition", boundary.opaqueDefinition());
    }

    /** Preserves explicit universal/null encoding and refuses to treat omitted definitions as universal. */
    private TemporalBoundary decodeTemporal(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "kind", "opaqueDefinition");
        BoundaryKind kind = decodeBoundaryKind(fields.get("kind"));
        Object definition = fields.get("opaqueDefinition");
        if (kind == BoundaryKind.UNIVERSAL) {
            requireNull(definition);
            return TemporalBoundary.universal();
        }
        return TemporalBoundary.constrained(asText(definition));
    }

    private Object encodeLocation(LocationBoundary boundary) {
        return object("kind", boundary.kind().name(), "opaqueDefinition", boundary.opaqueDefinition());
    }

    /** Preserves explicit universal/null encoding and refuses to treat omitted definitions as universal. */
    private LocationBoundary decodeLocation(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "kind", "opaqueDefinition");
        BoundaryKind kind = decodeBoundaryKind(fields.get("kind"));
        Object definition = fields.get("opaqueDefinition");
        if (kind == BoundaryKind.UNIVERSAL) {
            requireNull(definition);
            return LocationBoundary.universal();
        }
        return LocationBoundary.constrained(asText(definition));
    }

    private static BoundaryKind decodeBoundaryKind(Object value) {
        try {
            return BoundaryKind.valueOf(asText(value));
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("unknown policy boundary kind");
        }
    }

    private List<?> encodeMasks(List<TopicMask> masks) {
        return masks.stream().map(mask -> mask.isUniversal()
                ? object("kind", "UNIVERSAL")
                : object("kind", "ORDINARY", "expression", mask.getCanonicalExpression(),
                        "includeContainedElements", mask.isIncludeContainedElements())).toList();
    }

    /** Decodes each mask by its explicit kind, retaining the difference between universal and ordinary selectors. */
    private List<TopicMask> decodeMasks(Object value) {
        List<TopicMask> masks = new ArrayList<>();
        for (Object element : asList(value)) {
            Map<String, Object> fields = asObject(element);
            String kind = asText(fields.get("kind"));
            if (kind.equals("UNIVERSAL")) {
                requireKeys(fields, "kind");
                masks.add(TopicMask.all());
            } else if (kind.equals("ORDINARY")) {
                requireKeys(fields, "kind", "expression", "includeContainedElements");
                masks.add(TopicMask.fromCanonicalExpression(asText(fields.get("expression")),
                        asBoolean(fields.get("includeContainedElements"))));
            } else {
                throw new IllegalArgumentException("unknown TopicMask kind");
            }
        }
        return List.copyOf(masks);
    }

    private Map<String, Object> encodeProfile(AuthorisationProfile profile) {
        return object("id", profile.id(), "name", profile.name(),
                "authorisationProfileItemIds", profile.authorisationProfileItemIds(),
                "containedProfileIds", profile.containedProfileIds());
    }

    private AuthorisationProfile decodeProfile(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "id", "name", "authorisationProfileItemIds", "containedProfileIds");
        return new AuthorisationProfile(asText(fields.get("id")), asText(fields.get("name")),
                asTextList(fields.get("authorisationProfileItemIds")), asTextList(fields.get("containedProfileIds")));
    }

    private Role decodeRole(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "id", "name", "authorisationProfileItemIds", "containedProfileIds");
        return new Role(asText(fields.get("id")), asText(fields.get("name")),
                asTextList(fields.get("authorisationProfileItemIds")), asTextList(fields.get("containedProfileIds")));
    }

    private Map<String, Object> encodeRetrievalScope(RoleRetrievalScope scope) {
        return object("originatingNodeIds", scope.originatingNodeIds().stream()
                        .map(java.util.UUID::toString).toList(),
                "fromInclusive", scope.fromInclusive().toString(),
                "toExclusive", scope.toExclusive().toString());
    }

    private RoleRetrievalScope decodeRetrievalScope(Object value) {
        Map<String, Object> fields = asObject(value);
        requireKeys(fields, "originatingNodeIds", "fromInclusive", "toExclusive");
        List<String> nodeTexts = asTextList(fields.get("originatingNodeIds"));
        if (nodeTexts.size() > RoleRetrievalScope.MAX_ORIGINATING_NODES) {
            throw new IllegalArgumentException("originating node identity set exceeds its supported bound");
        }
        List<String> sortedNodeTexts = nodeTexts.stream().sorted().toList();
        if (nodeTexts.isEmpty() || !nodeTexts.equals(sortedNodeTexts)
                || nodeTexts.stream().distinct().count() != nodeTexts.size()) {
            throw new IllegalArgumentException("originating node identities must be non-empty, unique and sorted");
        }
        List<java.util.UUID> nodeIds = nodeTexts.stream().map(text -> {
            java.util.UUID id;
            try {
                id = java.util.UUID.fromString(text);
            } catch (IllegalArgumentException invalid) {
                throw new IllegalArgumentException("invalid originating node identity");
            }
            if (!id.toString().equals(text) || id.version() != 4) {
                throw new IllegalArgumentException("originating node identity must be canonical UUIDv4");
            }
            return id;
        }).toList();
        return new RoleRetrievalScope(new java.util.LinkedHashSet<>(nodeIds),
                decodeInstant(fields.get("fromInclusive")), decodeInstant(fields.get("toExclusive")));
    }

    private static java.time.Instant decodeInstant(Object value) {
        String text = asText(value);
        try {
            java.time.Instant instant = java.time.Instant.parse(text);
            if (!instant.toString().equals(text)) {
                throw new IllegalArgumentException("retrieval scope instants must be canonical ISO-8601");
            }
            return instant;
        } catch (java.time.DateTimeException invalid) {
            throw new IllegalArgumentException("invalid retrieval scope instant");
        }
    }

    private <T> Map<String, Object> encodeMap(Map<String, T> values,
                                               java.util.function.Function<T, Map<String, Object>> encoder) {
        Map<String, Object> result = new TreeMap<>();
        values.forEach((key, value) -> result.put(key, encoder.apply(value)));
        return result;
    }

    private <T> Map<String, T> decodeMap(Object value, java.util.function.Function<Object, T> decoder) {
        Map<String, Object> values = asObject(value);
        Map<String, T> result = new TreeMap<>();
        values.forEach((key, item) -> result.put(key, decoder.apply(item)));
        return result;
    }

    private static List<String> asTextList(Object value) {
        return asList(value).stream().map(PolicyRepositoryCodec::asText).toList();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asObject(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("expected JSON object");
        }
        for (Object key : map.keySet()) {
            if (!(key instanceof String)) {
                throw new IllegalArgumentException("expected string object keys");
            }
        }
        return (Map<String, Object>) map;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object value) {
        if (!(value instanceof List<?> list)) {
            throw new IllegalArgumentException("expected JSON array");
        }
        return (List<Object>) list;
    }

    private static String asText(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException("expected JSON string");
        }
        return text;
    }

    private static boolean asBoolean(Object value) {
        if (!(value instanceof Boolean result)) {
            throw new IllegalArgumentException("expected JSON boolean");
        }
        return result;
    }

    private static void requireNull(Object value) {
        if (value != null) {
            throw new IllegalArgumentException("universal boundary cannot include a constraint");
        }
    }

    private static void requireKeys(Map<String, Object> values, String... expected) {
        if (values.size() != expected.length || !values.keySet().containsAll(List.of(expected))) {
            throw new IllegalArgumentException("JSON object has missing or unknown fields");
        }
    }

    private static Map<String, Object> object(Object... keyValues) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (int index = 0; index < keyValues.length; index += 2) {
            result.put((String) keyValues[index], keyValues[index + 1]);
        }
        return result;
    }
}