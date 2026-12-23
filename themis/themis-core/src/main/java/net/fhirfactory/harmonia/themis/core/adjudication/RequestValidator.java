/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.adjudication;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.adjudication.datatypes.RequestValidationResult;
/**
 * Binds caller request values to host-established context and protected InformationUnit facts before policy
 * matching. IU-less operations are valid only when their registered host context explicitly declares that no IU
 * is required and the request carries no IU security labels. Runtime fact-source failures remain non-permitting.
 */
public final class RequestValidator {
    private final TrustedInformationUnitFacts informationUnitFacts;
    private final TrustedRequestContextFactsProvider requestContextFacts;

    /**
     * Installs the two independent trusted-fact sources required for request validation.
     *
     * @param informationUnitFacts source for exact-revision protected IU metadata
     * @param requestContextFacts source for host-established operation context
     * @throws NullPointerException if either source is {@code null}
     */
    public RequestValidator(TrustedInformationUnitFacts informationUnitFacts,
                            TrustedRequestContextFactsProvider requestContextFacts) {
        this.informationUnitFacts = Objects.requireNonNull(informationUnitFacts, "informationUnitFacts");
        this.requestContextFacts = Objects.requireNonNull(requestContextFacts, "requestContextFacts");
    }

    /**
     * Validates every member of one grouped request and stops at the first non-valid fact result.
     *
     * @param request grouped operation request to validate
     * @return verified only when the request is non-empty and every item has trusted complete facts
     */
    public RequestValidationResult validate(AuthorisationRequest request) {
        if (request == null || request.items().isEmpty()) {
            return RequestValidationResult.invalidFacts(ReasonCode.INVALID_REQUEST);
        }
        for (AuthorisationRequestItem item : request.items()) {
            RequestValidationResult result = validate(request.authorisationContextId(), item);
            if (!result.valid()) {
                return result;
            }
        }
        return RequestValidationResult.validFacts();
    }

    /**
     * Checks one item against its registered host context, then resolves the exact IU revision and compares
     * complete security-requirement sets. Caller facts are only claims; mismatches, missing authority and
     * source failures are distinct fail-closed reasons.
     *
     * @param registeredContextId host-registered intent identifier carried by the request
     * @param request request item whose facts must be verified
     * @return verified-facts sentinel only when every required fact is established and equal
     */
    public RequestValidationResult validate(String registeredContextId, AuthorisationRequestItem request) {
        if (registeredContextId == null || registeredContextId.isBlank()) {
            return RequestValidationResult.invalidFacts(ReasonCode.UNREGISTERED_CONTEXT);
        }
        if (request == null || request.targetIUConcept() == null || request.requestedFunction() == null
                || request.associatedInstant() == null || request.associatedLocation() == null
                || request.associatedLocation().isBlank()) {
            return RequestValidationResult.invalidFacts(ReasonCode.INVALID_REQUEST);
        }
        RequestContextFacts context = safelyResolveContext(registeredContextId, request);
        if (context == null) {
            return RequestValidationResult.invalidFacts(ReasonCode.UNREGISTERED_CONTEXT);
        }
        if (context.status() == FactsStatus.UNAVAILABLE) {
            return RequestValidationResult.invalidFacts(ReasonCode.AUTHORITY_UNAVAILABLE);
        }
        if (context.status() != FactsStatus.VERIFIED) {
            return RequestValidationResult.invalidFacts(ReasonCode.UNTRUSTED_REQUEST_FACTS);
        }
        if (context.invocationContext() != null && !context.invocationContext().equals(registeredContextId)
                || CompleteItemAdjudicator.requiresPurpose(registeredContextId) && context.invocationContext() == null
                || !sameTopic(request.targetIUConcept(), context.targetIUConcept())
                || !sameTopic(request.requestedFunction(), context.requestedFunction())
                || !request.associatedInstant().equals(context.associatedInstant())
                || !request.associatedLocation().equals(context.associatedLocation())
                || context.informationUnitRequired() != (request.targetIU() != null)) {
            return RequestValidationResult.invalidFacts(ReasonCode.UNTRUSTED_REQUEST_FACTS);
        }
        if (!context.informationUnitRequired()) {
            if (!request.dataSecurityRequirements().isEmpty()) {
                return RequestValidationResult.invalidFacts(ReasonCode.UNTRUSTED_REQUEST_FACTS);
            }
            return new RequestValidationResult(true, ReasonCode.VERIFIED_REQUEST_FACTS, context.invocationContext());
        }
        if (request.targetIU() == null || !sameTopic(request.targetIUConcept(), request.targetIU().concept())) {
            return RequestValidationResult.invalidFacts(ReasonCode.UNTRUSTED_REQUEST_FACTS);
        }
        InformationUnitFacts facts = safelyResolveIU(request);
        if (facts == null || facts.status() == FactsStatus.UNAVAILABLE) {
            return RequestValidationResult.invalidFacts(ReasonCode.IU_REVISION_UNAVAILABLE);
        }
        if (facts.status() != FactsStatus.VERIFIED || !request.targetIU().equals(facts.reference())) {
            return RequestValidationResult.invalidFacts(ReasonCode.UNTRUSTED_REQUEST_FACTS);
        }
        Set<String> requested = versionedTopics(request.dataSecurityRequirements());
        Set<String> trusted = versionedTopics(facts.securityRequirements());
        if (requested.size() != request.dataSecurityRequirements().size()
                || trusted.size() != facts.securityRequirements().size()) {
            return RequestValidationResult.invalidFacts(ReasonCode.INVALID_REQUEST);
        }
        if (!requested.equals(trusted)) {
            return RequestValidationResult.invalidFacts(ReasonCode.IU_REQUIREMENT_MISMATCH);
        }
        return new RequestValidationResult(true, ReasonCode.VERIFIED_REQUEST_FACTS, context.invocationContext());
    }

    /**
     * Converts a provider runtime failure to explicit unavailability because context-source outages cannot
     * safely be distinguished from absent authority by the adjudicator.
     */
    private RequestContextFacts safelyResolveContext(String registeredContextId, AuthorisationRequestItem request) {
        try {
            return requestContextFacts.resolve(registeredContextId, request);
        } catch (RuntimeException unavailable) {
            return new RequestContextFacts(FactsStatus.UNAVAILABLE, null, null, null, null);
        }
    }

    /**
     * Resolves the exact referenced IU and represents provider failure as unavailable rather than an empty
     * verified requirement set.
     */
    private InformationUnitFacts safelyResolveIU(AuthorisationRequestItem request) {
        try {
            return informationUnitFacts.resolve(request.targetIU());
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    private static boolean sameTopic(Topic left, Topic right) {
        return right != null && left.getCanonicalNameWithVersion().equals(right.getCanonicalNameWithVersion());
    }

    private static Set<String> versionedTopics(Iterable<Topic> topics) {
        Set<String> result = new HashSet<>();
        for (Topic topic : topics) {
            result.add(topic.getCanonicalNameWithVersion());
        }
        return new TreeSet<>(result);
    }
}