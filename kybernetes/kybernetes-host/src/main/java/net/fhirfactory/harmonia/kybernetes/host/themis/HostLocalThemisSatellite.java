/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.host.themis;

import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperationCatalogue;
import net.fhirfactory.harmonia.themis.api.authorisation.LocalAuthoriser;
import net.fhirfactory.harmonia.themis.api.context.AuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.api.facts.AuthorisationContextFactsSource;
import net.fhirfactory.harmonia.themis.api.facts.InformationUnitFacts;
import net.fhirfactory.harmonia.themis.api.facts.RequestContextFacts;
import net.fhirfactory.harmonia.themis.api.facts.valuesets.FactsStatus;
import net.fhirfactory.harmonia.themis.core.adjudication.CompleteItemAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.PolicyAdjudicator;
import net.fhirfactory.harmonia.themis.core.adjudication.RequestValidator;
import net.fhirfactory.harmonia.themis.core.composition.RoleCompositionResolver;
import net.fhirfactory.harmonia.themis.core.context.InMemoryAuthorisationContextRegistry;
import net.fhirfactory.harmonia.themis.core.context.RegisteredRequestContextFactsProvider;
import net.fhirfactory.harmonia.themis.core.distribution.JGroupsTransportConfiguration;
import net.fhirfactory.harmonia.themis.core.distribution.SatelliteControlChannel;
import net.fhirfactory.harmonia.themis.core.distribution.factory.SatelliteControlMessageCodec;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;
import net.fhirfactory.harmonia.themis.core.heartbeat.CentralHeartbeatVerifier;
import net.fhirfactory.harmonia.themis.core.heartbeat.factory.CentralHeartbeatCodec;
import net.fhirfactory.harmonia.themis.core.passport.PassportVerifier;
import net.fhirfactory.harmonia.themis.core.passport.factory.PassportCodec;
import net.fhirfactory.harmonia.themis.core.repository.factory.PolicyRepositoryCodec;
import net.fhirfactory.harmonia.themis.core.signature.Ed25519SignatureService;
import net.fhirfactory.harmonia.themis.core.signature.TrustAnchors;
import net.fhirfactory.harmonia.themis.core.snapshot.CryptographicSnapshotVerifier;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
import net.fhirfactory.harmonia.themis.satellite.SatelliteAgent;
import net.fhirfactory.harmonia.themis.satellite.SatelliteLocalAuthoriser;
import net.fhirfactory.harmonia.themis.satellite.authority.SatelliteAuthorityState;
import net.fhirfactory.harmonia.themis.satellite.authority.valuesets.AuthorityState;

/**
 * Host-local Themis Satellite composition for a Kybernetes CentralEngine or Agent host (HCRL software-0.0.2 DR-7).
 *
 * <p><b>What this class is.</b> A wiring of existing Themis Satellite and Core classes, nothing more. The local
 * Policy Decision Point is Themis's own {@link SatelliteLocalAuthoriser} running Themis's {@link PolicyAdjudicator}
 * against the signed policy snapshot that Themis Central distributes to the {@link SatelliteAgent}. Passport
 * verification, revocation currency, heartbeat bounds and snapshot verification are Themis's
 * {@link PassportVerifier}, {@link SatelliteAuthorityState}, {@link CentralHeartbeatVerifier} and
 * {@link CryptographicSnapshotVerifier}. Kybernetes contributes only what Themis requires every host to supply:</p>
 * <ol>
 *   <li>registration of its 13 operation contexts ({@link KybernetesOperationCatalogue}) <em>before</em> the
 *       Satellite is started and therefore before any governed use, verified against the release-governed Themis
 *       vocabulary by {@link GovernedKybernetesVocabulary} (DR-8.1);</li>
 *   <li>host-trusted request facts ({@link KybernetesHostRequestFacts}) for Kybernetes operations and an optional
 *       host-owned source for separately registered application contexts; and</li>
 *   <li>a fail-closed information-unit facts source. Kybernetes contexts are registered as not requiring an
 *       InformationUnit, so any IU lookup is unexpected and is reported as {@link FactsStatus#UNAVAILABLE}.</li>
 * </ol>
 *
 * <p><b>What this class is not.</b> It is not a second decision point, it holds no policy, it issues or revokes no
 * Passports and it cannot widen any grant. Themis Central remains authoritative for policy, Passport issuance,
 * renewal and revocation (DR-7 conditions 2, 3 and 5). Kybernetes route and Agent code only enforce the returned
 * decisions (condition 4).</p>
 *
 * <p><b>Sharing.</b> One instance may serve every Kybernetes component in the same process; the context registry
 * accepts exact duplicate registrations, so a co-located CentralEngine and Agent can share it (condition 8).</p>
 *
 * <p><b>Lifecycle and failure.</b> {@link #start()} opens the Themis control channel and requests registration
 * using the deployment-provisioned Satellite identity. Until Themis Central accepts the registration and a verified
 * heartbeat and snapshot are active, every decision is non-permit (NOT_REGISTERED or INDETERMINATE), which the
 * Kybernetes PEPs treat as deny. Heartbeat expiry, a failed verification or a transport failure blocks authority
 * again. {@link #close()} stops the Satellite and leaves authority blocked.</p>
 */
public final class HostLocalThemisSatellite implements AutoCloseable {
    private final InMemoryAuthorisationContextRegistry contextRegistry;
    private final KybernetesOperationCatalogue operations;
    private final SatelliteAuthorityState authorityState;
    private final SatelliteLocalAuthoriser localAuthoriser;
    private final SatelliteAgent satelliteAgent;
    private final PassportCodec passportCodec;
    private final CanonicalJsonCodec jsonCodec;
    private final AtomicBoolean started = new AtomicBoolean();
    private final AtomicBoolean closed = new AtomicBoolean();

    /**
     * Composes the Satellite over a caller-supplied Themis control channel. Production uses
     * {@link #overJGroups}; a test may supply another implementation of the same Themis channel contract.
     *
     * @param settings deployment-provisioned Satellite identity and bounds
     * @param trustAnchors deployment-provisioned Themis Central public keys
     * @param channel Themis Satellite control channel bound to {@code settings.satelliteNodeId()}
     * @param clock trusted host clock
     * @throws NullPointerException if a dependency is null
     * @throws IllegalStateException if local contexts do not match the governed Themis vocabulary
     */
    public HostLocalThemisSatellite(HostSatelliteSettings settings, Supplier<TrustAnchors> trustAnchors,
                                    SatelliteControlChannel channel, Clock clock) {
        this(settings, trustAnchors, channel, clock, null);
    }

    /**
     * Composes a host Satellite with an additional source for host-owned non-Kybernetes contexts.
     *
     * <p>The extra source is consulted only for contexts outside the fixed 13-operation Kybernetes catalogue. It
     * cannot change the Kybernetes context facts and must independently establish time/location instead of echoing
     * untrusted request claims.</p>
     *
     * @param settings deployment-provisioned Satellite identity and bounds
     * @param trustAnchors deployment-provisioned Themis Central public keys
     * @param channel Themis Satellite control channel bound to {@code settings.satelliteNodeId()}
     * @param clock trusted host clock
     * @param additionalHostFacts optional host-owned fact source for separately registered application contexts
     * @throws NullPointerException if a required dependency is null
     * @throws IllegalStateException if local contexts do not match the governed Themis vocabulary
     */
    public HostLocalThemisSatellite(HostSatelliteSettings settings, Supplier<TrustAnchors> trustAnchors,
                                    SatelliteControlChannel channel, Clock clock,
                                    AuthorisationContextFactsSource additionalHostFacts) {
        Objects.requireNonNull(settings, "settings");
        Objects.requireNonNull(trustAnchors, "trustAnchors");
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(clock, "clock");
        jsonCodec = new CanonicalJsonCodec();
        passportCodec = new PassportCodec(jsonCodec);
        PolicyValidator validator = new PolicyValidator();
        PolicyRepositoryCodec repositoryCodec = new PolicyRepositoryCodec(jsonCodec);
        CentralHeartbeatCodec heartbeatCodec = new CentralHeartbeatCodec(jsonCodec);
        Ed25519SignatureService signatures = new Ed25519SignatureService();

        contextRegistry = new InMemoryAuthorisationContextRegistry();
        operations = new KybernetesOperationCatalogue(contextRegistry);
        // DR-8.1: refuse to compose a host whose contexts diverge from the release-governed Themis vocabulary.
        GovernedKybernetesVocabulary.verify(operations, GovernedKybernetesVocabulary.governedCatalogue());
        RegisteredRequestContextFactsProvider contextFacts = new RegisteredRequestContextFactsProvider(
                contextRegistry, new CompositeHostRequestFacts(operations, clock, settings.maximumRequestAge(),
                        additionalHostFacts));
        RequestValidator requestValidator = new RequestValidator(
                reference -> new InformationUnitFacts(FactsStatus.UNAVAILABLE, reference, List.of()), contextFacts);
        PolicyAdjudicator adjudicator = new PolicyAdjudicator(validator, new RoleCompositionResolver(validator),
                requestValidator, new CompleteItemAdjudicator(), clock);

        authorityState = new SatelliteAuthorityState(settings.trustedCentralNodeIds(),
                settings.disconnectedOperationBound(), clock);
        PassportVerifier passportVerifier = new PassportVerifier(trustAnchors, passportCodec, signatures,
                authorityState, clock);
        localAuthoriser = new SatelliteLocalAuthoriser(authorityState, passportVerifier, adjudicator, clock);
        CentralHeartbeatVerifier heartbeatVerifier = new CentralHeartbeatVerifier(trustAnchors, heartbeatCodec,
                signatures, clock, settings.heartbeatMaximumAge(), settings.heartbeatMaximumFutureSkew());
        CryptographicSnapshotVerifier snapshotVerifier = new CryptographicSnapshotVerifier(trustAnchors,
                repositoryCodec, validator, signatures);
        satelliteAgent = new SatelliteAgent(settings.satelliteNodeId(), settings.identityEvidence(), channel,
                authorityState, heartbeatVerifier, snapshotVerifier, localAuthoriser, settings.pollingInterval());
    }

    /**
     * Production factory: composes the Satellite over Themis's protected JGroups Satellite control channel.
     *
     * @param settings deployment-provisioned Satellite identity and bounds
     * @param trustAnchors deployment-provisioned Themis Central public keys
     * @param themisClusterName Themis control cluster name
     * @param transport authenticated and encrypted Themis JGroups transport configuration
     * @param clock trusted host clock
     * @return unstarted host-local Satellite
     * @throws NullPointerException if a required argument is null
     * @throws IllegalStateException if local contexts do not match the governed Themis vocabulary
     */
    public static HostLocalThemisSatellite overJGroups(HostSatelliteSettings settings,
                                                       Supplier<TrustAnchors> trustAnchors,
                                                       String themisClusterName,
                                                       JGroupsTransportConfiguration transport, Clock clock) {
        return overJGroups(settings, trustAnchors, themisClusterName, transport, clock, null);
    }

    /**
     * Production factory with an optional host-owned fact source for separately registered application contexts.
     *
     * @param settings deployment-provisioned Satellite identity and bounds
     * @param trustAnchors deployment-provisioned Themis Central public keys
     * @param themisClusterName Themis control cluster name
     * @param transport authenticated and encrypted Themis JGroups transport configuration
     * @param clock trusted host clock
     * @param additionalHostFacts independent facts provider for application-owned contexts
     * @return unstarted host-local Satellite
     */
    public static HostLocalThemisSatellite overJGroups(HostSatelliteSettings settings,
                                                       Supplier<TrustAnchors> trustAnchors,
                                                       String themisClusterName,
                                                       JGroupsTransportConfiguration transport, Clock clock,
                                                       AuthorisationContextFactsSource additionalHostFacts) {
        Objects.requireNonNull(settings, "settings");
        CanonicalJsonCodec json = new CanonicalJsonCodec();
        SatelliteControlMessageCodec wireCodec = new SatelliteControlMessageCodec(json, new CentralHeartbeatCodec(json));
        SatelliteControlChannel channel = new net.fhirfactory.harmonia.themis.satellite.distribution
                .JGroupsSatelliteControlChannel(settings.satelliteNodeId(), themisClusterName, transport, wireCodec);
        return new HostLocalThemisSatellite(settings, trustAnchors, channel, clock, additionalHostFacts);
    }

    /**
     * Starts the Themis Satellite. Contexts are already registered by construction, so no governed Kybernetes
     * operation can be adjudicated against an unregistered context.
     *
     * @throws Exception if the Themis channel cannot start; authority remains blocked
     * @throws IllegalStateException if already started or closed
     */
    public void start() throws Exception {
        if (closed.get()) {
            throw new IllegalStateException("host-local Themis Satellite is closed");
        }
        if (!started.compareAndSet(false, true)) {
            throw new IllegalStateException("host-local Themis Satellite is already started");
        }
        try {
            satelliteAgent.start();
        } catch (Exception failure) {
            started.set(false);
            throw failure;
        }
    }

    /**
     * Returns the Themis local authoriser to which every Kybernetes PEP delegates.
     *
     * @return Themis policy decision point; non-permit states remain denials
     */
    public LocalAuthoriser localAuthoriser() {
        return localAuthoriser;
    }

    /**
     * Returns the host context registry holding the 13 verified Kybernetes contexts and any pre-start host contexts.
     *
     * @return registry shared with the composed Themis authoriser
     */
    public AuthorisationContextRegistry contextRegistry() {
        return contextRegistry;
    }

    /**
     * Returns the Kybernetes operation catalogue bound to this Satellite's registry.
     *
     * @return operation catalogue whose contexts were verified at composition
     */
    public KybernetesOperationCatalogue operations() {
        return operations;
    }

    /**
     * Returns the current Themis Satellite authority state, for diagnostics and readiness only. Reading this value
     * does not grant Kybernetes processing permission or clear a control restriction by itself.
     *
     * @return current Themis Satellite authority state
     */
    public AuthorityState authorityState() {
        return authorityState.state();
    }

    /**
     * Returns the canonical Themis Passport codec used by the HTTP Passport header.
     *
     * @return codec for the existing Themis Passport representation
     */
    public PassportCodec passportCodec() {
        return passportCodec;
    }

    /**
     * Returns the canonical Themis JSON codec shared by this composition.
     *
     * @return canonical JSON codec
     */
    public CanonicalJsonCodec jsonCodec() {
        return jsonCodec;
    }

    /**
     * Stops the Satellite and blocks local authority; repeated close calls have no further effect.
     *
     * @throws Exception if the Themis Satellite cannot stop cleanly; authority is blocked in the {@code finally}
     *                   path even when shutdown reports failure
     */
    @Override
    public void close() throws Exception {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        try {
            satelliteAgent.close();
        } finally {
            authorityState.block();
        }
    }

    /** Routes exact registered Kybernetes contexts to their fixed fact source and other contexts to the host source. */
    private static final class CompositeHostRequestFacts implements AuthorisationContextFactsSource {
        private final Set<String> kybernetesContexts;
        private final KybernetesHostRequestFacts kybernetesFacts;
        private final AuthorisationContextFactsSource additionalHostFacts;

        private CompositeHostRequestFacts(KybernetesOperationCatalogue operations, Clock clock,
                                          Duration maximumRequestAge,
                                          AuthorisationContextFactsSource additionalHostFacts) {
            this.kybernetesContexts = Arrays.stream(KybernetesOperation.values())
                    .map(operation -> operations.context(operation).id()).collect(java.util.stream.Collectors.toUnmodifiableSet());
            this.kybernetesFacts = new KybernetesHostRequestFacts(clock, maximumRequestAge);
            this.additionalHostFacts = additionalHostFacts;
        }

        @Override
        public RequestContextFacts resolve(String registeredContextId,
                                           net.fhirfactory.harmonia.model.core.security.authorisation
                                                   .AuthorisationRequestItem request) {
            if (registeredContextId == null || request == null) {
                return new RequestContextFacts(FactsStatus.INVALID, null, null, null, null);
            }
            if (kybernetesContexts.contains(registeredContextId)) {
                return kybernetesFacts.resolve(registeredContextId, request);
            }
            if (additionalHostFacts != null) {
                return additionalHostFacts.resolve(registeredContextId, request);
            }
            return new RequestContextFacts(FactsStatus.UNAVAILABLE, null, null, null, null);
        }
    }
}
