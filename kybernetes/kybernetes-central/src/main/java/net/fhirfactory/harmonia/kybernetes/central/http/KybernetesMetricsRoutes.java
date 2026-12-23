/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import com.sun.net.httpserver.HttpExchange;
import java.time.Clock;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import net.fhirfactory.harmonia.kybernetes.api.security.KybernetesOperation;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.central.state.StateCacheSnapshot;
import net.fhirfactory.harmonia.model.core.security.passport.SignedPassport;
import net.fhirfactory.harmonia.themis.core.encoding.CanonicalJsonCodec;

/**
 * Themis-authorised, observational metrics projection with bounded service and evidence labels. It reports current
 * epochs and derived status, but does not expose component identities or clinical content. The service metric named
 * {@code kybernetes_service_evidence_current} is evaluated against the injected trusted clock for each scrape.
 */
final class KybernetesMetricsRoutes {
    private final OperationAuthorizer authorizer;
    private final SnapshotSupplier snapshotSupplier;
    private final CanonicalJsonCodec jsonCodec;
    private final Clock clock;

    /** Binds the existing OAM authorization boundary and a fresh current-state supplier. */
    KybernetesMetricsRoutes(OperationAuthorizer authorizer, SnapshotSupplier snapshotSupplier,
                            CanonicalJsonCodec jsonCodec, Clock clock) {
        this.authorizer = Objects.requireNonNull(authorizer, "authorizer");
        this.snapshotSupplier = Objects.requireNonNull(snapshotSupplier, "snapshotSupplier");
        this.jsonCodec = Objects.requireNonNull(jsonCodec, "jsonCodec");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Serves only a fresh, authorised operational metrics snapshot. */
    void metrics(HttpExchange exchange) throws Exception {
        if (!KybernetesHttpSupport.requireRoute(exchange, "/metrics", "GET", jsonCodec)) {
            return;
        }
        if (authorizer.authorize(exchange, KybernetesOperation.METRICS_READ) == null) {
            return;
        }
        StateCacheSnapshot snapshot = snapshotSupplier.get();
        String text = "# TYPE kybernetes_state_epoch gauge\n"
                + "kybernetes_state_epoch " + snapshot.source().currentState().stateEpoch() + "\n"
                + "# TYPE kybernetes_control_epoch gauge\n"
                + "kybernetes_control_epoch " + snapshot.source().authority().controlEpoch() + "\n"
                + "# TYPE kybernetes_operational gauge\n"
                + "kybernetes_operational "
                + (snapshot.operationalStatus()
                == net.fhirfactory.harmonia.kybernetes.api.domain.OperationalStatus.OPERATIONAL ? "1\n" : "0\n")
                + "# TYPE kybernetes_target_readiness gauge\n"
                + "kybernetes_target_readiness{readiness=\"" + snapshot.assessment().readiness().name()
                + "\"} 1\n"
                + "# TYPE kybernetes_service_functional_members gauge\n"
                + serviceMetrics(snapshot.serviceAssessments(), clock.instant());
        KybernetesHttpSupport.respond(exchange, 200, "text/plain; version=0.0.4; charset=utf-8",
                text.getBytes(StandardCharsets.UTF_8));
    }

    static String serviceMetrics(List<ServiceAssessment> services, Instant now) {
        StringBuilder metrics = new StringBuilder();
        services.forEach(service -> {
            metrics.append("kybernetes_service_functional_members{service=\"").append(service.serviceId())
                    .append("\"} ").append(service.functionalMembers()).append('\n');
            metrics.append("kybernetes_service_expected_members{service=\"").append(service.serviceId())
                    .append("\"} ").append(service.expectedMembers()).append('\n');
            metrics.append("kybernetes_service_evidence_current{service=\"").append(service.serviceId())
                    .append("\"} ").append(service.isCurrentAt(now) ? "1\n" : "0\n");
            metrics.append("kybernetes_service_condition{service=\"").append(service.serviceId())
                    .append("\",condition=\"").append(service.condition().name()).append("\"} 1\n");
        });
        return metrics.toString();
    }

    /** Themis operation boundary for observational metrics reads. */
    @FunctionalInterface
    interface OperationAuthorizer {
        SignedPassport authorize(HttpExchange exchange, KybernetesOperation operation) throws Exception;
    }

    /** Supplies a fresh authority-derived snapshot; metrics do not read persistence directly. */
    @FunctionalInterface
    interface SnapshotSupplier {
        StateCacheSnapshot get() throws Exception;
    }
}