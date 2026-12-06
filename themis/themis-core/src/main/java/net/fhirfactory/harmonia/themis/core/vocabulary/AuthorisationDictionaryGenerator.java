/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.vocabulary;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.fhirfactory.harmonia.model.core.information.entity.factory.InformationVocabulary;
import net.fhirfactory.harmonia.model.core.information.entity.valuesets.FhirR4ResourceType;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.naming.TopicEntry;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;

/**
 * Loads BL-0011's governed vocabulary source, validates its repository content,
 * and deterministically generates the checked-in infrastructure-free dictionary.
 */
public final class AuthorisationDictionaryGenerator {
    public static final String DEFINITION_RESOURCE =
            "/net/fhirfactory/harmonia/themis/api/vocabulary/themis-foundation-vocabulary.json";
    private static final int MAX_DEFINITION_BYTES = 2 * 1024 * 1024;
    private final CanonicalJsonCodec json;
    private final PolicyRepositoryCodec policyCodec;
    private final PolicyValidator policyValidator;

    public AuthorisationDictionaryGenerator(CanonicalJsonCodec json,
                                            PolicyRepositoryCodec policyCodec,
                                            PolicyValidator policyValidator) {
        this.json = Objects.requireNonNull(json, "json");
        this.policyCodec = Objects.requireNonNull(policyCodec, "policyCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
    }

    /** Loads and validates the packaged release vocabulary definitions. */
    public PolicyRepositoryContent loadDefaultPolicyRepository() {
        try (InputStream input = AuthorisationDictionaryGenerator.class.getResourceAsStream(DEFINITION_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("governed vocabulary resource is missing");
            }
            return loadPolicyRepository(readBounded(input));
        } catch (IOException failure) {
            throw new IllegalStateException("governed vocabulary resource could not be read", failure);
        }
    }

    /** Generates exact Java source for the packaged definitions and dictionary helper signature. */
    public String generateDefaultSource() {
        try (InputStream input = AuthorisationDictionaryGenerator.class.getResourceAsStream(DEFINITION_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("governed vocabulary resource is missing");
            }
            return generateSource(readBounded(input));
        } catch (IOException failure) {
            throw new IllegalStateException("governed vocabulary resource could not be read", failure);
        }
    }

    /** Loads policy content from an explicit definition document for tests and build tooling. */
    public PolicyRepositoryContent loadPolicyRepository(byte[] definitionBytes) {
        Definition definition = parse(definitionBytes);
        return definition.policyRepository();
    }

    /** Generates deterministic Java source without creating files or changing the build. */
    public String generateSource(byte[] definitionBytes) {
        return render(parse(definitionBytes));
    }

    private Definition parse(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_DEFINITION_BYTES) {
            throw new IllegalArgumentException("vocabulary definition is empty or exceeds its configured bound");
        }
        Map<String, Object> root = object(json.decode(bytes));
        keys(root, "dictionary", "fhirPatientSchema", "policyRepository", "release", "topics");
        String release = text(root.get("release"));
        Map<String, Object> topicValues = object(root.get("topics"));
        Map<String, Topic> topics = new java.util.TreeMap<>();
        topicValues.forEach((id, raw) -> {
            validId(id);
            Map<String, Object> fields = object(raw);
            keys(fields, "canonical", "code", "codeSystem", "display", "version");
            String canonical = text(fields.get("canonical"));
            Topic topic = Topic.fromCanonicalNameWithVersion(canonical);
            verifyTopicIdentity(topic, text(fields.get("code")), text(fields.get("version")));
            topics.put(id, topic);
        });
        if (!topics.keySet().containsAll(List.of("patientRecord", "access", "change", "confidential"))) {
            throw new IllegalArgumentException("vocabulary omits a required Topic identity");
        }
        Map<String, Object> fhirSchema = object(root.get("fhirPatientSchema"));
        keys(fhirSchema, "canonical", "code", "codeSystem", "display", "factory", "resourceType", "version");
        if (!"InformationVocabulary.fhirR4ResourceSchema".equals(text(fhirSchema.get("factory")))) {
            throw new IllegalArgumentException("FHIR schema must use the governed Calliope factory");
        }
        FhirR4ResourceType resourceType = FhirR4ResourceType.valueOf(text(fhirSchema.get("resourceType")));
        Topic fhirPatientSchema = InformationVocabulary.fhirR4ResourceSchema(resourceType);
        if (!fhirPatientSchema.getCanonicalNameWithVersion().equals(text(fhirSchema.get("canonical")))) {
            throw new IllegalArgumentException("FHIR schema Topic differs from the Calliope release definition");
        }
        Map<String, Object> dictionary = object(root.get("dictionary"));
        keys(dictionary, "changeContextId", "changeFunctionTopic", "changeMethodName", "className",
                "contextId", "functionCorrespondence", "functionTopic", "methodName", "patientConceptTopic",
                "securityRequirementsSource", "securityTopic");
        String className = text(dictionary.get("className"));
        String methodName = text(dictionary.get("methodName"));
        String changeMethodName = text(dictionary.get("changeMethodName"));
        if (!"AuthorisationDictionary".equals(className)
                || !methodName.matches("[a-z][A-Za-z0-9]{0,63}")
                || !changeMethodName.matches("[a-z][A-Za-z0-9]{0,63}")) {
            throw new IllegalArgumentException("dictionary source identity or helper method is invalid");
        }
        if (!"UNRESOLVED_WITH_CRUD_OR_TRANSPORT".equals(text(dictionary.get("functionCorrespondence")))) {
            throw new IllegalArgumentException("unresolved ACCESS correspondence must remain explicit");
        }
        String contextId = text(dictionary.get("contextId"));
        String changeContextId = text(dictionary.get("changeContextId"));
        String targetTopicId = text(dictionary.get("patientConceptTopic"));
        String functionTopicId = text(dictionary.get("functionTopic"));
        String changeFunctionTopicId = text(dictionary.get("changeFunctionTopic"));
        String securityTopicId = text(dictionary.get("securityTopic"));
        requireTopic(topics, targetTopicId);
        requireTopic(topics, functionTopicId);
        requireTopic(topics, changeFunctionTopicId);
        requireTopic(topics, securityTopicId);
        if (!"TRUSTED_EXACT_IU_REVISION".equals(text(dictionary.get("securityRequirementsSource")))) {
            throw new IllegalArgumentException("request vocabulary must preserve exact-revision trusted facts");
        }
        Map<String, Object> policyObject = object(root.get("policyRepository"));
        PolicyRepositoryContent policyRepository = policyCodec.decode(json.encode(policyObject));
        if (!release.equals(policyRepository.softwareRelease())) {
            throw new IllegalArgumentException("vocabulary release differs from its governed repository content");
        }
        PolicyValidationResult validation = policyValidator.validate(policyRepository);
        if (!validation.valid()) {
            throw new IllegalArgumentException("vocabulary policy repository is invalid: "
                    + validation.issues().getFirst().code());
        }
        return new Definition(release, contextId, methodName, changeContextId, changeMethodName,
                topics, resourceType, policyRepository);
    }

    private static void verifyTopicIdentity(Topic topic, String code, String version) {
        TopicEntry last = topic.getEntries().getLast();
        if (!last.getValue().equals(code) || !last.getVersion().orElse("").equals(version)) {
            throw new IllegalArgumentException("Topic code/version metadata differs from its canonical identity");
        }
    }

    private static void requireTopic(Map<String, Topic> topics, String id) {
        if (!topics.containsKey(id)) {
            throw new IllegalArgumentException("dictionary request refers to an unknown Topic identifier");
        }
    }

    private static void validId(String id) {
        if (!id.matches("[a-z][A-Za-z0-9]{0,63}")) {
            throw new IllegalArgumentException("vocabulary Topic identifier is invalid");
        }
    }

    private byte[] readBounded(InputStream input) throws IOException {
        byte[] bytes = input.readNBytes(MAX_DEFINITION_BYTES + 1);
        if (bytes.length > MAX_DEFINITION_BYTES) {
            throw new IOException("vocabulary definition exceeds its configured bound");
        }
        return bytes;
    }

    private String render(Definition definition) {
        String patientConcept = javaString(definition.topics().get("patientRecord").getCanonicalNameWithVersion());
        String access = javaString(definition.topics().get("access").getCanonicalNameWithVersion());
        String change = javaString(definition.topics().get("change").getCanonicalNameWithVersion());
        String confidential = javaString(definition.topics().get("confidential").getCanonicalNameWithVersion());
        return """
                /* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
                package net.fhirfactory.harmonia.themis.api.vocabulary;

                import java.time.Instant;
                import java.util.List;
                import java.util.Objects;
                import java.util.UUID;
                import net.fhirfactory.harmonia.model.core.information.entity.factory.InformationVocabulary;
                import net.fhirfactory.harmonia.model.core.information.entity.valuesets.FhirR4ResourceType;
                import net.fhirfactory.harmonia.model.core.naming.Topic;
                import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
                import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
                import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;

                /**
                 * Generated from the software-0.0.0 governed vocabulary definitions.
                 *
                 * <p>The helper creates a request envelope only. Themis still resolves trusted
                 * request context and exact-revision IU facts before adjudication. ACCESS is a
                 * Themis-native function Topic; its mapping to REST/CRUD/transport semantics is
                 * explicitly unresolved and is not supplied here.</p>
                 */
                public final class AuthorisationDictionary {
                    public static final String SOFTWARE_RELEASE = "%s";
                    public static final String FUNCTION_CORRESPONDENCE_STANDING = "UNRESOLVED_WITH_CRUD_OR_TRANSPORT";
                    public static final String PATIENT_ACCESS_CONTEXT_ID = "%s";
                    public static final String PATIENT_CHANGE_CONTEXT_ID = "%s";
                    public static final Topic PATIENT_RECORD_CONCEPT = Topic.fromCanonicalNameWithVersion(
                            "%s");
                    public static final Topic ACCESS_FUNCTION = Topic.fromCanonicalNameWithVersion(
                            "%s");
                    public static final Topic CHANGE_FUNCTION = Topic.fromCanonicalNameWithVersion(
                            "%s");
                    public static final Topic CONFIDENTIAL_REQUIREMENT = Topic.fromCanonicalNameWithVersion(
                            "%s");
                    public static final Topic FHIR_R4_PATIENT_CONTENT_SCHEMA =
                            InformationVocabulary.fhirR4ResourceSchema(FhirR4ResourceType.%s);

                    private AuthorisationDictionary() {
                    }

                    /** Creates the release's typed Patient-information request using the exact target IU reference. */
                    public static AuthorisationRequest %s(
                            UUID requestId,
                            InformationUnitReference targetIU,
                            List<Topic> verifiedSecurityRequirements,
                            Instant associatedInstant,
                            String associatedLocation) {
                        return request(requestId, targetIU, verifiedSecurityRequirements, associatedInstant,
                                associatedLocation, ACCESS_FUNCTION, PATIENT_ACCESS_CONTEXT_ID);
                    }

                    /** Creates a typed Themis CHANGE request; no external CRUD mapping is implied. */
                    public static AuthorisationRequest %s(
                            UUID requestId,
                            InformationUnitReference targetIU,
                            List<Topic> verifiedSecurityRequirements,
                            Instant associatedInstant,
                            String associatedLocation) {
                        return request(requestId, targetIU, verifiedSecurityRequirements, associatedInstant,
                                associatedLocation, CHANGE_FUNCTION, PATIENT_CHANGE_CONTEXT_ID);
                    }

                    private static AuthorisationRequest request(
                            UUID requestId,
                            InformationUnitReference targetIU,
                            List<Topic> verifiedSecurityRequirements,
                            Instant associatedInstant,
                            String associatedLocation,
                            Topic function,
                            String contextId) {
                        Objects.requireNonNull(targetIU, "targetIU");
                        if (!PATIENT_RECORD_CONCEPT.getCanonicalNameWithVersion()
                                .equals(targetIU.concept().getCanonicalNameWithVersion())) {
                            throw new IllegalArgumentException("target IU does not match the governed Patient-record concept");
                        }
                        AuthorisationRequestItem item = new AuthorisationRequestItem(PATIENT_RECORD_CONCEPT,
                                verifiedSecurityRequirements, targetIU, function, associatedInstant, associatedLocation);
                        return new AuthorisationRequest(requestId, contextId, List.of(item));
                    }
                }
                """.formatted(javaString(definition.release()), javaString(definition.contextId()),
                javaString(definition.changeContextId()), patientConcept, access, change, confidential,
                definition.fhirResourceType().name(), javaString(definition.methodName()),
                javaString(definition.changeMethodName()))
                .stripTrailing();
    }

    private static String javaString(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> object(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("vocabulary object is invalid");
        }
        return (Map<String, Object>) map;
    }

    private static String text(Object value) {
        if (!(value instanceof String text) || text.isBlank()) {
            throw new IllegalArgumentException("vocabulary text field is invalid");
        }
        return text;
    }

    private static void keys(Map<String, Object> fields, String... required) {
        if (fields.size() != required.length || !fields.keySet().containsAll(List.of(required))) {
            throw new IllegalArgumentException("vocabulary object has missing or unknown fields");
        }
    }

    private record Definition(String release, String contextId, String methodName,
                              String changeContextId, String changeMethodName,
                              Map<String, Topic> topics, FhirR4ResourceType fhirResourceType,
                              PolicyRepositoryContent policyRepository) {
    }
}