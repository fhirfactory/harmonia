/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.vocabulary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.GroupedAuthorisationDecision;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.DecisionOutcome;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.repository.RepositoryRevision;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Proves definition-to-source correspondence and build-time type safety of generated request helpers. */
class AuthorisationDictionaryGeneratorTest {
    private final CanonicalJsonCodec json = new CanonicalJsonCodec();
    private final PolicyValidator validator = new PolicyValidator();
    private final PolicyRepositoryCodec policyCodec = new PolicyRepositoryCodec(json);
    private final AuthorisationDictionaryGenerator generator =
            new AuthorisationDictionaryGenerator(json, policyCodec, validator);

    @Test
    @DisplayName("THEMIS-VOCAB-0003.01 Regeneration matches the governed definition")
    void generatedDictionaryExactlyMatchesTheGovernedDefinitionSource() throws Exception {
        String generated = generator.generateDefaultSource();
        Path apiClasses = Path.of(net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.class
                .getProtectionDomain().getCodeSource().getLocation().toURI());
        Path apiModule = apiClasses.getParent().getParent();
        Path sourceFile = apiModule.resolve("src/main/java/net/fhirfactory/harmonia/themis/api/vocabulary/AuthorisationDictionary.java");
        String checkedInSource = Files.readString(sourceFile);
        int firstDifference = firstDifference(checkedInSource, generated);
        assertEquals(checkedInSource, generated, "first difference=" + firstDifference
                + ", expected length=" + checkedInSource.length() + ", generated length=" + generated.length()
                + ", expected tail=" + visibleTail(checkedInSource) + ", generated tail=" + visibleTail(generated));
        PolicyRepositoryContent content = generator.loadDefaultPolicyRepository();
        assertTrue(validator.validate(content).valid());
        assertTrue(content.roles().containsKey("role.patient-reader"));
    }

    @Test
    @DisplayName("THEMIS-VOCAB-0003.03 Generated and direct requests share exact-fact adjudication")
    void generatedAndDirectRequestsShareTheSameTrustedFactAndAdjudicationPath() {
        var target = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        Topic requirement = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.CONFIDENTIAL_REQUIREMENT;
        InformationUnitReference reference = new InformationUnitReference(target,
                UUID.fromString("a6c381e2-866d-44ce-925f-4e1590f48c8e"), 7);
        Instant at = Instant.parse("2026-01-01T00:00:00Z");
        UUID requestId = UUID.fromString("b1451f71-1385-49c5-b891-6693520cda0f");
        List<Topic> requirements = List.of(requirement);
        AuthorisationRequest generated = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                .patientInformationAccess(requestId, reference, requirements, at, "fixture-location");
        AuthorisationRequest direct = new AuthorisationRequest(requestId, "patient.access.check", List.of(
                new AuthorisationRequestItem(target, requirements, reference,
                        net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.ACCESS_FUNCTION,
                        at, "fixture-location")));
        PolicyRepositoryContent content = generator.loadDefaultPolicyRepository();
        RequestValidator facts = requestValidator(reference, requirements, at);
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator,
                new RoleCompositionResolver(validator), facts, new CompleteItemAdjudicator(),
                Clock.fixed(at, ZoneOffset.UTC));
        RepositoryRevision revision = new RepositoryRevision(1, policyCodec.sha256(content));

        GroupedAuthorisationDecision generatedDecision = adjudicator.adjudicate(content, revision,
                "role.patient-reader", generated);
        GroupedAuthorisationDecision directDecision = adjudicator.adjudicate(content, revision,
                "role.patient-reader", direct);
        AuthorisationRequest change = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary
                .patientInformationChange(UUID.randomUUID(), reference, requirements, at, "fixture-location");
        GroupedAuthorisationDecision changeDecision = adjudicator.adjudicate(content, revision,
                "role.patient-reader", change);

        assertEquals(DecisionOutcome.PERMIT, generatedDecision.outcome());
        assertEquals(generatedDecision.outcome(), directDecision.outcome());
        assertEquals(generatedDecision.reason(), directDecision.reason());
        assertEquals(DecisionOutcome.DENY, changeDecision.outcome());
        assertEquals(generated.items().getFirst().requestedFunction().getCanonicalNameWithVersion(),
                direct.items().getFirst().requestedFunction().getCanonicalNameWithVersion());
    }

    @Test
    @DisplayName("THEMIS-VOCAB-0003.02 Incompatible generated-helper types fail compilation")
    void generatedHelperRejectsIncompatibleJavaTypesAtCompileTime(@TempDir Path directory) throws IOException {
        var compiler = ToolProvider.getSystemJavaCompiler();
        assertTrue(compiler != null, "JDK compiler is required for generated API conformance testing");
        Path source = directory.resolve("IncompatibleDictionaryUse.java");
        Files.writeString(source, """
                import java.time.Instant;
                import java.util.List;
                import java.util.UUID;
                import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;
                import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.InformationUnitReference;
                class IncompatibleDictionaryUse {
                    void invalid(InformationUnitReference reference) {
                        AuthorisationDictionary.patientInformationAccess(UUID.randomUUID(), reference,
                                List.of("not-a-Topic"), Instant.EPOCH, "location");
                    }
                }
                """);
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        try (var manager = compiler.getStandardFileManager(diagnostics, null, null)) {
            Iterable<? extends JavaFileObject> files = manager.getJavaFileObjects(source.toFile());
            boolean compiled = compiler.getTask(null, manager, diagnostics,
                    List.of("-proc:none", "-classpath", classpath, "-d", directory.toString()), null, files).call();
            assertFalse(compiled, "a string label must not compile where governed Topic facts are required");
            assertTrue(diagnostics.getDiagnostics().stream()
                    .anyMatch(diagnostic -> diagnostic.getKind() == javax.tools.Diagnostic.Kind.ERROR));
        }
    }

    private RequestValidator requestValidator(InformationUnitReference expectedReference,
                                              List<Topic> expectedRequirements, Instant expectedAt) {
        TrustedInformationUnitFacts iuFacts = reference ->
                new InformationUnitFacts(FactsStatus.VERIFIED, expectedReference, expectedRequirements);
        InMemoryAuthorisationContextRegistry registry = new InMemoryAuthorisationContextRegistry();
        Topic concept = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.PATIENT_RECORD_CONCEPT;
        Topic function = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.ACCESS_FUNCTION;
        Topic changeFunction = net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary.CHANGE_FUNCTION;
        registry.register(new AuthorisationContext("patient.access.check", concept, function));
        registry.register(new AuthorisationContext("patient.change.check", concept, changeFunction));
        TrustedRequestContextFactsProvider contextFacts = new RegisteredRequestContextFactsProvider(registry,
                (contextId, request) -> new RequestContextFacts(FactsStatus.VERIFIED, concept,
                        contextId.equals("patient.change.check") ? changeFunction : function,
                        expectedAt, request.associatedLocation()));
        return new RequestValidator(iuFacts, contextFacts);
    }

    private static int firstDifference(String expected, String actual) {
        int limit = Math.min(expected.length(), actual.length());
        for (int index = 0; index < limit; index++) {
            if (expected.charAt(index) != actual.charAt(index)) {
                return index;
            }
        }
        return expected.length() == actual.length() ? -1 : limit;
    }

    private static String visibleTail(String value) {
        int start = Math.max(0, value.length() - 12);
        return value.substring(start).replace("\n", "\\n").replace("\r", "\\r");
    }
}