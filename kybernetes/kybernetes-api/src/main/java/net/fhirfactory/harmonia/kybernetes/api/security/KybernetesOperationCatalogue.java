/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kybernetes.api.security;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequest;
import net.fhirfactory.harmonia.model.core.security.authorisation.AuthorisationRequestItem;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContext;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.vocabulary.AuthorisationDictionary;

/**
 * Kybernetes-owned business-operation contexts bound to Themis-native function Topics.
 * The host registers these selectors; registration creates no role or permission.
 *
 * <p>Themis privileges match on information concept, function, time and location only; the context identifier is
 * not a policy dimension. Each privilege class that policy must be able to grant separately therefore uses its own
 * Kybernetes-owned information concept: Operational-Target-State administration, Agent participation, global
 * control, and read-only operational state. An Agent participation grant consequently cannot imply global hold,
 * recovery or target activation, and vice versa. The Themis function vocabulary (ACCESS/CHANGE) is unchanged.</p>
 *
 * <p><b>Governed vocabulary (DR-8.1).</b> The four concepts and all 13 contexts are registered in the release-governed
 * Themis vocabulary ({@code themis-foundation-vocabulary.json}, release {@code software-0.0.2}) as
 * {@code kybernetesAgentParticipation}, {@code kybernetesGlobalControl}, {@code kybernetesOperationalTarget} and
 * {@code kybernetesOperationalState}. The canonical names below are those governed identities. This module depends
 * only on {@code themis-api}, so the host composition ({@code kybernetes-host}) verifies at start-up that every
 * context registered here is identical to its governed definition and refuses to start on any divergence.</p>
 */
public final class KybernetesOperationCatalogue {
    private static final Topic TARGET_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.2=Themis.Concept:000\\.001=KybernetesOperationalTarget");
    private static final Topic SYSTEM_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.2=Themis.Concept:000\\.001=KybernetesOperationalState");
    private static final Topic AGENT_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.2=Themis.Concept:000\\.001=KybernetesAgentParticipation");
    private static final Topic CONTROL_CONCEPT = Topic.fromCanonicalNameWithVersion(
            "Domain=Health.Owner=Harmonia.Standard:software-0\\.0\\.2=Themis.Concept:000\\.001=KybernetesGlobalControl");
    private static final String LOCATION = "Harmonia.Kybernetes";
    private final Map<KybernetesOperation, AuthorisationContext> contexts =
            new EnumMap<>(KybernetesOperation.class);

    /**
     * Registers immutable operation intent in the same host context registry used by the Themis enforcer. Context
     * registration selects the policy vocabulary but creates no Role, privilege, Passport, or authorisation result.
     * Host composition performs the separate governed-vocabulary correspondence check before use.
     *
     * @param registry host-local Themis context registry shared with the enforcer
     * @throws NullPointerException if {@code registry} is null
     * @throws RuntimeException if the registry rejects a duplicate or conflicting context
     */
    public KybernetesOperationCatalogue(AuthorisationContextRegistry registry) {
        Objects.requireNonNull(registry, "registry");
        define(registry, KybernetesOperation.TARGET_READ, "kybernetes.target.read",
                TARGET_CONCEPT, AuthorisationDictionary.ACCESS_FUNCTION);
        define(registry, KybernetesOperation.TARGET_ACTIVATE, "kybernetes.target.activate",
                TARGET_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.TARGET_ROLLBACK, "kybernetes.target.rollback",
                TARGET_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.AGENT_REGISTER, "kybernetes.agent.register",
                AGENT_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.AGENT_DEREGISTER, "kybernetes.agent.deregister",
                AGENT_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.AGENT_HEARTBEAT, "kybernetes.agent.heartbeat",
                AGENT_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.AGENT_OBSERVATION, "kybernetes.agent.observation",
                AGENT_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.AGENT_STATE_READ, "kybernetes.agent.state.read",
                AGENT_CONCEPT, AuthorisationDictionary.ACCESS_FUNCTION);
        // Inert under DR-3: retained for the accepted 13-context inventory; no route or workflow uses it. It keeps
        // its original concept/function (OperationalState + CHANGE). The governed Kybernetes policy grants only ACCESS
        // on OperationalState, so no Role is authorised for it and Agent participation cannot imply it.
        define(registry, KybernetesOperation.SYSTEM_HALT_REPORT, "kybernetes.system-halt.report",
                SYSTEM_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.GLOBAL_HOLD, "kybernetes.control.global-hold",
                CONTROL_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.GLOBAL_RECOVERY, "kybernetes.control.global-recovery",
                CONTROL_CONCEPT, AuthorisationDictionary.CHANGE_FUNCTION);
        define(registry, KybernetesOperation.SYSTEM_STATE_READ, "kybernetes.system-state.read",
                SYSTEM_CONCEPT, AuthorisationDictionary.ACCESS_FUNCTION);
        define(registry, KybernetesOperation.METRICS_READ, "kybernetes.metrics.read",
                SYSTEM_CONCEPT, AuthorisationDictionary.ACCESS_FUNCTION);
    }

    /**
     * Creates the exact host-context-bound request for a single business operation. The caller supplies only the
     * operation and evaluation instant; the fixed context supplies the information concept, function and location so
     * callers cannot widen the request by choosing arbitrary policy facts.
     *
     * @param operation registered operation to evaluate
     * @param now host-selected request time
     * @return request bound to the operation's registered Themis context
     * @throws NullPointerException if an argument is null or the operation has no registered context
     */
    public AuthorisationRequest request(KybernetesOperation operation, Instant now) {
        Objects.requireNonNull(operation, "operation");
        Objects.requireNonNull(now, "now");
        AuthorisationContext context = Objects.requireNonNull(contexts.get(operation), "registered operation context");
        AuthorisationRequestItem item = new AuthorisationRequestItem(context.expectedConcept(), List.of(), null,
                context.expectedFunction(), now, LOCATION);
        return new AuthorisationRequest(UUID.randomUUID(), context.id(), List.of(item));
    }

    /**
     * Returns the registered information concept for an operation so policy authors and verification can bind
     * privileges to the exact privilege class rather than to a broad wildcard. The returned concept is descriptive;
     * only Themis adjudication determines whether a Passport is authorised.
     *
     * @param operation registered Kybernetes operation
     * @return immutable concept Topic registered for the operation
     * @throws NullPointerException if {@code operation} is null or has no registered context
     */
    public Topic concept(KybernetesOperation operation) {
        Objects.requireNonNull(operation, "operation");
        return Objects.requireNonNull(contexts.get(operation), "registered operation context").expectedConcept();
    }

    /**
     * Returns the host-trusted location value carried by every Kybernetes request. The host request-facts source
     * must return exactly this value; a caller cannot supply an alternative location.
     *
     * @return non-blank Kybernetes host location label
     */
    public static String hostLocation() {
        return LOCATION;
    }

    /**
     * Returns the exact context registered for an operation, so composition and verification can compare it with the
     * governed Themis vocabulary definition.
     *
     * @param operation registered Kybernetes operation
     * @return immutable registered context
     * @throws NullPointerException if {@code operation} is null or has no registered context
     */
    public AuthorisationContext context(KybernetesOperation operation) {
        Objects.requireNonNull(operation, "operation");
        return Objects.requireNonNull(contexts.get(operation), "registered operation context");
    }

    /** Binds one enum operation to its fixed context identity, concept, and Themis-native function. */
    private void define(AuthorisationContextRegistry registry, KybernetesOperation operation,
                        String contextId, Topic concept, Topic function) {
        AuthorisationContext context = new AuthorisationContext(contextId, concept, function, false);
        registry.register(context);
        contexts.put(operation, context);
    }
}