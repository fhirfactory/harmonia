/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.vocabulary;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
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
 * Loads the release-governed Themis vocabulary source, validates its repository content, and deterministically generates
 * the checked-in infrastructure-free dictionary. It rejects changes to the required vocabulary identity,
 * trusted-fact standing or unresolved external function correspondence instead of manufacturing new semantics;
 * generated source remains in themis-api while validation and code generation remain build-time Core duties.
 */
public final class AuthorisationDictionaryGenerator {
    public static final String DEFINITION_RESOURCE =
            "/net/fhirfactory/harmonia/themis/api/vocabulary/themis-foundation-vocabulary.json";
    private static final int MAX_DEFINITION_BYTES = 2 * 1024 * 1024;
    private final CanonicalJsonCodec json;
    private final PolicyRepositoryCodec policyCodec;
    private final PolicyValidator policyValidator;

    /**
     * Configures canonical parsing, policy decoding and whole-repository validation for the governed definition.
     *
     * @param json bounded JSON parser for vocabulary definitions
     * @param policyCodec repository value codec for the embedded generic policy
     * @param policyValidator validator for embedded policy completeness and supported semantics
     * @throws NullPointerException if any collaborator is {@code null}
     */
    public AuthorisationDictionaryGenerator(CanonicalJsonCodec json,
                                            PolicyRepositoryCodec policyCodec,
                                            PolicyValidator policyValidator) {
        this.json = Objects.requireNonNull(json, "json");
        this.policyCodec = Objects.requireNonNull(policyCodec, "policyCodec");
        this.policyValidator = Objects.requireNonNull(policyValidator, "policyValidator");
    }

    /**
     * Loads the bundled software-release definition, enforces its byte bound and validates the embedded policy.
     *
     * @return immutable policy repository represented by the packaged vocabulary
     * @throws IllegalStateException if the resource is missing or cannot be read
     * @throws IllegalArgumentException if the definition or its policy is malformed or invalid
     */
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

    /**
     * Loads the release-governed infrastructure operation inventory after the same strict schema and policy checks.
     *
     * @return immutable operation definitions keyed by their stable release identifiers
     * @throws IllegalStateException if the vocabulary resource is missing or unreadable
     * @throws IllegalArgumentException if the schema, operation mapping or embedded policy is invalid
     */
    public Map<String, InfrastructureOperationCatalogue.Definition> loadDefaultInfrastructureOperations() {
        try (InputStream input = AuthorisationDictionaryGenerator.class.getResourceAsStream(DEFINITION_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("governed vocabulary resource is missing");
            }
            return parse(readBounded(input)).infrastructureOperations();
        } catch (IOException failure) {
            throw new IllegalStateException("governed vocabulary resource could not be read", failure);
        }
    }

    /**
     * Renders the deterministic dictionary source corresponding to the packaged release vocabulary without writing files.
     *
     * @return exact Java source text for the checked-in generated API helper
     * @throws IllegalStateException if the resource is missing or cannot be read
     * @throws IllegalArgumentException if the definition fails schema or policy validation
     */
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

    /**
     * Parses and validates repository content embedded in an explicit definition, useful to tests and build tooling.
     *
     * @param definitionBytes bounded UTF-8 vocabulary-definition document
     * @return immutable decoded repository content after semantic validation
     * @throws IllegalArgumentException if the document is malformed, oversized or policy-invalid
     */
    public PolicyRepositoryContent loadPolicyRepository(byte[] definitionBytes) {
        Definition definition = parse(definitionBytes);
        return definition.policyRepository();
    }

    /**
     * Parses a supplied vocabulary definition and renders source without creating files or mutating build state.
     *
     * @param definitionBytes bounded UTF-8 vocabulary-definition document
     * @return deterministic Java source text for the definition's dictionary
     * @throws IllegalArgumentException if the definition is malformed, out of bounds or semantically invalid
     */
    public String generateSource(byte[] definitionBytes) {
        return render(parse(definitionBytes));
    }

    /** Applies the fixed definition schema, identity checks and embedded repository validation before rendering. */
    private Definition parse(byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_DEFINITION_BYTES) {
            throw new IllegalArgumentException("vocabulary definition is empty or exceeds its configured bound");
        }
        Map<String, Object> root = object(json.decode(bytes));
        keys(root, "dictionary", "fhirPatientSchema", "infrastructureOperations", "policyRepository", "release",
                "topics");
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
        if (!topics.keySet().containsAll(List.of("patientRecord", "access", "change", "confidential",
                "policyRepository", "roleEligibility", "satelliteRegistration", "authorityCurrency",
                "repositorySnapshot", "centralStatus", "echoOperationalEvent",
                "kybernetesAgentParticipation", "kybernetesGlobalControl", "kybernetesOperationalTarget",
                "kybernetesOperationalState"))) {
            throw new IllegalArgumentException("vocabulary omits a required Topic identity");
        }
        Map<String, InfrastructureOperationCatalogue.Definition> infrastructureOperations =
                parseInfrastructureOperations(object(root.get("infrastructureOperations")), topics);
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
                topics, resourceType, policyRepository, infrastructureOperations);
    }

    /** Validates every operation-to-context mapping and refuses duplicate context identities. */
    private static Map<String, InfrastructureOperationCatalogue.Definition> parseInfrastructureOperations(
            Map<String, Object> operationValues, Map<String, Topic> topics) {
        Map<String, InfrastructureOperationCatalogue.Definition> operations = new TreeMap<>();
        Set<String> contexts = new HashSet<>();
        operationValues.forEach((id, raw) -> {
            validId(id);
            Map<String, Object> fields = object(raw);
            keys(fields, "conceptTopic", "contextId", "functionTopic", "informationUnitRequired", "source");
            String contextId = text(fields.get("contextId"));
            String conceptId = text(fields.get("conceptTopic"));
            String functionId = text(fields.get("functionTopic"));
            String source = text(fields.get("source"));
            if (!contexts.add(contextId)) {
                throw new IllegalArgumentException("infrastructure operation contexts must be unique");
            }
            operations.put(id, new InfrastructureOperationCatalogue.Definition(id, contextId,
                    requiredTopic(topics, conceptId), requiredTopic(topics, functionId),
                    booleanValue(fields.get("informationUnitRequired")), source));
        });
        if (!operations.keySet().containsAll(List.of("repositoryPolicyLoad", "repositorySnapshotRead",
                "passportIssue", "passportRenew", "passportRevoke", "passportSelectedRoleChange",
                "roleEligibilityGrant", "roleEligibilityRevoke",
                "satelliteRegister", "satelliteHeartbeat", "satellitePoll", "satelliteSnapshotRetrieve",
                "centralReadiness", "echoSyncAdmission", "echoAsyncAdmission", "echoAcknowledgement",
                "echoRetrieval",
                "kybernetesTargetRead", "kybernetesTargetActivate", "kybernetesTargetRollback",
                "kybernetesAgentRegister", "kybernetesAgentDeregister", "kybernetesAgentHeartbeat",
                "kybernetesAgentObservation", "kybernetesAgentStateRead", "kybernetesSystemHaltReport",
                "kybernetesGlobalHold", "kybernetesGlobalRecovery", "kybernetesSystemStateRead",
                "kybernetesMetricsRead", "kybernetesThemisIntegrityReport",
                "kleioSubmit", "kleioJournalImport", "kleioReadMetadata", "kleioReadDigest",
                "kleioReadValue", "kleioReadReference", "kleioDisclose"))) {
            throw new IllegalArgumentException("vocabulary omits required infrastructure operation definitions");
        }
        return Map.copyOf(operations);
    }

    private static Topic requiredTopic(Map<String, Topic> topics, String id) {
        Topic topic = topics.get(id);
        if (topic == null) {
            throw new IllegalArgumentException("infrastructure operation refers to an unknown Topic identifier");
        }
        return topic;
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
        String echoOperationalEvent = javaString(
                definition.topics().get("echoOperationalEvent").getCanonicalNameWithVersion());
        InfrastructureOperationCatalogue.Definition echoSyncAdmission =
                definition.infrastructureOperations().get("echoSyncAdmission");
        InfrastructureOperationCatalogue.Definition echoAsyncAdmission =
                definition.infrastructureOperations().get("echoAsyncAdmission");
        InfrastructureOperationCatalogue.Definition echoAcknowledgement =
                definition.infrastructureOperations().get("echoAcknowledgement");
        InfrastructureOperationCatalogue.Definition echoRetrieval =
                definition.infrastructureOperations().get("echoRetrieval");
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
                 * Generated application helper for the release-specific Themis vocabulary. The constants identify
                 * governed Patient and Echo information, infrastructure operation contexts and native function Topics;
                 * they are vocabulary values, not external CRUD mappings or policy grants.
                 *
                 * <p>Each helper creates a typed request envelope only. The receiving boundary must still
                 * establish trusted context and exact-revision IU facts before Core adjudicates it. ACCESS
                 * and CHANGE are Themis-native function Topics; their correspondence to REST/CRUD/transport
                 * operations remains explicitly unresolved and is not supplied by this class.</p>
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
                    public static final Topic FORWARD_FUNCTION = Topic.fromCanonicalNameWithVersion(
                            "%s");
                    public static final Topic CONFIDENTIAL_REQUIREMENT = Topic.fromCanonicalNameWithVersion(
                            "%s");
                    public static final Topic FHIR_R4_PATIENT_CONTENT_SCHEMA =
                            InformationVocabulary.fhirR4ResourceSchema(FhirR4ResourceType.%s);
                    public static final Topic ECHO_OPERATIONAL_EVENT = Topic.fromCanonicalNameWithVersion(
                            "%s");
                    public static final String ECHO_SYNC_ADMISSION_OPERATION = "%s";
                    public static final String ECHO_SYNC_ADMISSION_CONTEXT_ID = "%s";
                    public static final String ECHO_ASYNC_ADMISSION_OPERATION = "%s";
                    public static final String ECHO_ASYNC_ADMISSION_CONTEXT_ID = "%s";
                    public static final String ECHO_ACKNOWLEDGEMENT_OPERATION = "%s";
                    public static final String ECHO_ACKNOWLEDGEMENT_CONTEXT_ID = "%s";
                    public static final String ECHO_RETRIEVAL_OPERATION = "%s";
                    public static final String ECHO_RETRIEVAL_CONTEXT_ID = "%s";

                    private AuthorisationDictionary() {
                    }

                    /**
                     * Creates a Patient-information access request bound to the exact supplied IU reference.
                     * Trusted requirement facts and host context must still be established by the receiving boundary.
                     *
                     * @param requestId identifier used to correlate this grouped request
                     * @param targetIU exact Patient InformationUnit identity and revision
                     * @param verifiedSecurityRequirements requirements asserted in the request and later checked
                     *        against trusted facts for this exact revision
                     * @param associatedInstant operation time to be compared with trusted host context
                     * @param associatedLocation operation location to be compared with trusted host context
                     * @return one-item request using the release's Patient concept, ACCESS function and access context
                     * @throws NullPointerException if a required request field or target IU is absent
                     * @throws IllegalArgumentException if the IU concept is not the governed Patient concept
                     */
                    public static AuthorisationRequest %s(
                            UUID requestId,
                            InformationUnitReference targetIU,
                            List<Topic> verifiedSecurityRequirements,
                            Instant associatedInstant,
                            String associatedLocation) {
                        return request(requestId, targetIU, verifiedSecurityRequirements, associatedInstant,
                                associatedLocation, ACCESS_FUNCTION, PATIENT_ACCESS_CONTEXT_ID);
                    }

                    /**
                     * Creates a Patient-information CHANGE request without asserting an external operation mapping.
                     * The receiving boundary must establish trusted requirement and context facts before adjudication.
                     *
                     * @param requestId identifier used to correlate this grouped request
                     * @param targetIU exact Patient InformationUnit identity and revision
                     * @param verifiedSecurityRequirements requirements asserted in the request and later checked
                     *        against trusted facts for this exact revision
                     * @param associatedInstant operation time to be compared with trusted host context
                     * @param associatedLocation operation location to be compared with trusted host context
                     * @return one-item request using the release's Patient concept, CHANGE function and change context
                     * @throws NullPointerException if a required request field or target IU is absent
                     * @throws IllegalArgumentException if the IU concept is not the governed Patient concept
                     */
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
                javaString(definition.changeContextId()), patientConcept, access, change,
                javaString(definition.topics().get("forward").getCanonicalNameWithVersion()), confidential,
                definition.fhirResourceType().name(), echoOperationalEvent,
                javaString(echoSyncAdmission.id()), javaString(echoSyncAdmission.contextId()),
                javaString(echoAsyncAdmission.id()), javaString(echoAsyncAdmission.contextId()),
                javaString(echoAcknowledgement.id()), javaString(echoAcknowledgement.contextId()),
                javaString(echoRetrieval.id()), javaString(echoRetrieval.contextId()),
                javaString(definition.methodName()),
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

    private static boolean booleanValue(Object value) {
        if (!(value instanceof Boolean result)) {
            throw new IllegalArgumentException("vocabulary Boolean field is invalid");
        }
        return result;
    }

    private static void keys(Map<String, Object> fields, String... required) {
        if (fields.size() != required.length || !fields.keySet().containsAll(List.of(required))) {
            throw new IllegalArgumentException("vocabulary object has missing or unknown fields");
        }
    }

    /** Keep each vocabulary entry paired with its registered enforcement description. */
    private record Definition(String release, String contextId, String methodName,
                              String changeContextId, String changeMethodName,
                              Map<String, Topic> topics, FhirR4ResourceType fhirResourceType,
                              PolicyRepositoryContent policyRepository,
                              Map<String, InfrastructureOperationCatalogue.Definition> infrastructureOperations) {
    }
}