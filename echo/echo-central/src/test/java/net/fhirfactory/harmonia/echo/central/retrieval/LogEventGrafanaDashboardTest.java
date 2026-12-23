/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fhirfactory.harmonia.echo.api.event.LogEventFactory;
import net.fhirfactory.harmonia.echo.api.valuesets.LogClassification;
import net.fhirfactory.harmonia.echo.api.valuesets.LogComponent;
import net.fhirfactory.harmonia.echo.api.valuesets.LogOperation;
import net.fhirfactory.harmonia.echo.api.valuesets.LogSeverity;
import org.junit.jupiter.api.Test;

/** Keeps the maintained Grafana selectors aligned with fields emitted by the Retrieval API. */
class LogEventGrafanaDashboardTest {
    private static final Pattern COLUMN_LIST = Pattern.compile("\\\"columns\\\"\\s*:\\s*\\[(.*?)]", Pattern.DOTALL);
    private static final Pattern SELECTOR = Pattern.compile("\\\"selector\\\"\\s*:\\s*\\\"([^\\\"]+)\\\"");
    private static final Pattern JSON_FIELD = Pattern.compile("\\\"([A-Za-z][A-Za-z0-9]*)\\\"\\s*:");

    @Test
    void everyDashboardSelectorIsPresentInTheRetrievalResponse() throws IOException {
        String dashboard = Files.readString(Path.of("..", "..", "deployment", "echo", "grafana", "dashboards",
                "harmonia-logging.json"));
        String response = LogEventJsonWriter.write(List.of(new RetrievedLogEvent(
                new LogEventFactory(java.util.UUID.fromString("123e4567-e89b-42d3-a456-426614174001"),
                        Clock.fixed(Instant.parse("2026-12-11T00:00:00Z"), ZoneOffset.UTC))
                        .create(LogSeverity.INFO, LogComponent.APPLICATION, LogOperation.APPLICATION_EVENT,
                                LogClassification.APPLICATION_EVENT),
                SourceProvenanceStatus.HISTORICAL_UNVERIFIED)));
        Set<String> responseFields = captures(JSON_FIELD, response);

        Matcher panelColumns = COLUMN_LIST.matcher(dashboard);
        int panelCount = 0;
        while (panelColumns.find()) {
            Set<String> selectors = captures(SELECTOR, panelColumns.group(1));
            assertFalse(selectors.isEmpty(), "Each dashboard panel must declare at least one selector");
            assertTrue(responseFields.containsAll(selectors),
                    () -> "Dashboard selectors absent from Retrieval response: " + difference(selectors, responseFields));
            panelCount++;
        }

        assertEquals(2, panelCount, "Both maintained logging panels must be checked");
    }

    private static Set<String> captures(Pattern pattern, String input) {
        Set<String> values = new HashSet<>();
        Matcher matcher = pattern.matcher(input);
        while (matcher.find()) {
            values.add(matcher.group(1));
        }
        return values;
    }

    private static Set<String> difference(Set<String> requested, Set<String> available) {
        Set<String> missing = new HashSet<>(requested);
        missing.removeAll(available);
        return missing;
    }
}
