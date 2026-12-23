/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.themis;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogue;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.core.vocabulary.AuthorisationDictionaryGenerator;
import net.fhirfactory.harmonia.themis.core.vocabulary.InfrastructureOperationCatalogue;

/**
 * Verifies that the Kybernetes operation contexts a host registers are exactly the ones registered in the
 * release-governed Themis vocabulary (HCRL software-0.0.2 DR-8.1).
 *
 * <p><b>Why this exists.</b> {@code kybernetes-api} depends only on {@code themis-api}, so its
 * {@link KybernetesOperationCatalogue} declares the four Kybernetes concepts and 14 contexts directly. The governed
 * source of truth is the Themis vocabulary loaded by Themis's own {@link InfrastructureOperationCatalogue}. This class
 * compares the two, and the host refuses to compose its Themis Satellite if they differ. A divergence therefore stops
 * the host at start-up rather than silently changing which policy grants apply.</p>
 *
 * <p><b>What is compared.</b> For each of the 14 operations: the context identifier exists in the governed vocabulary,
 * and its information concept, function and InformationUnit requirement are identical. In addition, the governed
 * vocabulary must contain no other {@code kybernetes.*} context, so a context cannot be added to the vocabulary
 * without also being represented (and reviewed) in Kybernetes.</p>
 *
 * <p><b>What is not done.</b> No context, permission or policy is created here; this is a read-only correspondence
 * check over existing Themis classes.</p>
 */
public final class GovernedKybernetesVocabulary {
    /** Governed context-identifier prefix reserved for Kybernetes operations. */
    public static final String CONTEXT_PREFIX = "kybernetes.";

    private GovernedKybernetesVocabulary() {
    }

    /**
     * Loads the governed Themis infrastructure-operation catalogue using existing Themis classes.
     *
     * @return governed catalogue loaded from the release-governed vocabulary resource
     * @throws IllegalArgumentException when the governed vocabulary is malformed or omits required definitions
     * @throws RuntimeException if the governed vocabulary cannot be loaded by the existing Themis machinery
     */
    public static InfrastructureOperationCatalogue governedCatalogue() {
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        return new InfrastructureOperationCatalogue(new AuthorisationDictionaryGenerator(json,
                new PolicyRepositoryCodec(json), new PolicyValidator()));
    }

    /**
     * Verifies exact correspondence between the registered Kybernetes contexts and the governed vocabulary.
     *
     * @param registered contexts registered by this host
     * @param governed governed Themis infrastructure-operation catalogue
     * @throws IllegalStateException naming the first divergent context; the message contains identifiers only
     * @throws NullPointerException if either catalogue is null
     */
    public static void verify(KybernetesOperationCatalogue registered, InfrastructureOperationCatalogue governed) {
        Objects.requireNonNull(governed, "governed");
        verify(registered, governed.definitions());
    }

    /**
     * Verifies correspondence against an explicit governed definition inventory, keyed by governed operation id.
     *
     * @param registered contexts registered by this host
     * @param governed governed infrastructure-operation definitions
     * @throws IllegalStateException naming the first divergent context; the message contains identifiers only
     * @throws NullPointerException if either argument is null
     */
    public static void verify(KybernetesOperationCatalogue registered,
                              Map<String, InfrastructureOperationCatalogue.Definition> governed) {
        Objects.requireNonNull(registered, "registered");
        Objects.requireNonNull(governed, "governed");
        Set<String> expectedContextIds = new TreeSet<>();
        for (KybernetesOperation operation : KybernetesOperation.values()) {
            AuthorisationContext context = registered.context(operation);
            expectedContextIds.add(context.id());
            InfrastructureOperationCatalogue.Definition definition = governed.values().stream()
                    .filter(candidate -> candidate.contextId().equals(context.id())).findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "KYBERNETES_CONTEXT_NOT_GOVERNED " + context.id()));
            if (!definition.concept().equals(context.expectedConcept())
                    || !definition.function().equals(context.expectedFunction())
                    || definition.informationUnitRequired() != context.informationUnitRequired()) {
                throw new IllegalStateException("KYBERNETES_CONTEXT_DIVERGES_FROM_GOVERNED_VOCABULARY "
                        + context.id());
            }
        }
        Set<String> governedContextIds = new TreeSet<>();
        for (InfrastructureOperationCatalogue.Definition definition : governed.values()) {
            if (definition.contextId().startsWith(CONTEXT_PREFIX)) {
                governedContextIds.add(definition.contextId());
            }
        }
        if (!governedContextIds.equals(expectedContextIds)) {
            throw new IllegalStateException("KYBERNETES_GOVERNED_CONTEXT_INVENTORY_DIVERGES");
        }
    }
}
