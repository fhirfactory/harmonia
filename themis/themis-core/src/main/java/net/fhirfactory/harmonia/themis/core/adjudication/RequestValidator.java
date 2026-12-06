/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.adjudication;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.model.core.security.authorisation.valuesets.ReasonCode;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedInformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.TrustedRequestContextFactsProvider;

import net.fhirfactory.harmonia.themis.core.adjudication.datatypes.RequestValidationResult;
/** Validates requests against trusted context and exact-revision IU security facts. */
public final class RequestValidator {
    private final TrustedInformationUnitFacts informationUnitFacts;
    private final TrustedRequestContextFactsProvider requestContextFacts;

    public RequestValidator(TrustedInformationUnitFacts informationUnitFacts,
                            TrustedRequestContextFactsProvider requestContextFacts) {
        this.informationUnitFacts = Objects.requireNonNull(informationUnitFacts, "informationUnitFacts");
        this.requestContextFacts = Objects.requireNonNull(requestContextFacts, "requestContextFacts");
    }

    /** Validates all grouped request members; no incomplete or unknown fact is a wildcard. */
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

    /** Validates one request member against injected authoritative fact sources. */
    public RequestValidationResult validate(String registeredContextId, AuthorisationRequestItem request) {
        if (registeredContextId == null || registeredContextId.isBlank()) {
            return RequestValidationResult.invalidFacts(ReasonCode.UNREGISTERED_CONTEXT);
        }
        if (request == null || request.targetIUConcept() == null || request.requestedFunction() == null
                || request.associatedInstant() == null || request.associatedLocation() == null
                || request.associatedLocation().isBlank()) {
            return RequestValidationResult.invalidFacts(ReasonCode.INVALID_REQUEST);
        }
        if (request.targetIU() == null
                || !sameTopic(request.targetIUConcept(), request.targetIU().concept())) {
            return RequestValidationResult.invalidFacts(ReasonCode.UNTRUSTED_REQUEST_FACTS);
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
        if (!sameTopic(request.targetIUConcept(), context.targetIUConcept())
                || !sameTopic(request.requestedFunction(), context.requestedFunction())
                || !request.associatedInstant().equals(context.associatedInstant())
                || !request.associatedLocation().equals(context.associatedLocation())) {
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
        return RequestValidationResult.validFacts();
    }

    private RequestContextFacts safelyResolveContext(String registeredContextId, AuthorisationRequestItem request) {
        try {
            return requestContextFacts.resolve(registeredContextId, request);
        } catch (RuntimeException unavailable) {
            return new RequestContextFacts(FactsStatus.UNAVAILABLE, null, null, null, null);
        }
    }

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