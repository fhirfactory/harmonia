/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.central.http;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceAssessment;
import net.fhirfactory.harmonia.kybernetes.api.domain.ServiceCondition;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Proves the exported service-evidence freshness gauge expires independently of source authority. */
class KybernetesMetricsRoutesTest {
    private static final Instant NOW = Instant.parse("2026-12-16T00:00:00Z");

    @Test
    @DisplayName("KYBERNETES-STATUS-0002 service evidence gauge reflects the supplied scrape time")
    void evidenceFreshnessGaugeUsesCurrentTime() {
        ServiceAssessment assessment = new ServiceAssessment("echo-sync", ServiceCondition.AVAILABLE, 1, 1,
                true, NOW.minusSeconds(1), NOW.plusSeconds(5), Set.of("central-a"), "AVAILABLE");

        assertTrue(KybernetesMetricsRoutes.serviceMetrics(List.of(assessment), NOW)
                .contains("kybernetes_service_evidence_current{service=\"echo-sync\"} 1"));
        assertTrue(KybernetesMetricsRoutes.serviceMetrics(List.of(assessment), NOW.plusSeconds(5))
                .contains("kybernetes_service_evidence_current{service=\"echo-sync\"} 0"));
    }
}