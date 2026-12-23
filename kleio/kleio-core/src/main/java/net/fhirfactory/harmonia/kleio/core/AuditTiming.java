/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.io.InputStream;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/**
 * Immutable effective settings for one compatible Kleio deployment. Parse the whole profile
 * before starting threads or opening channels. There are no missing-value replacements.
 */
public final class AuditTiming {
    private static final Map<String, String> UNITS = Map.ofEntries(
            Map.entry("agent.submission", "ms"),
            Map.entry("satellite.mandatoryDelay", "ms"),
            Map.entry("satellite.highDelay", "ms"),
            Map.entry("satellite.mediumDelay", "ms"),
            Map.entry("satellite.lowDelay", "ms"),
            Map.entry("persistence.overall", "ms"),
            Map.entry("persistence.acquire", "ms"),
            Map.entry("persistence.transaction", "ms"),
            Map.entry("persistence.commit", "ms"),
            Map.entry("persistence.cleanup", "ms"),
            Map.entry("agent.retryInitial", "ms"),
            Map.entry("agent.retryFactor", "factor"),
            Map.entry("agent.retryCap", "ms"),
            Map.entry("agent.retryJitter", "ms"),
            Map.entry("agent.attempts", "count"),
            Map.entry("agent.retryCycle", "ms"),
            Map.entry("agent.escalation", "ms"),
            Map.entry("agent.cycleInitial", "ms"),
            Map.entry("agent.cycleFactor", "factor"),
            Map.entry("agent.cycleCap", "ms"),
            Map.entry("agent.cycleJitter", "ms"),
            Map.entry("agent.recoveryJitter", "ms"),
            Map.entry("agent.concurrent", "count"),
            Map.entry("agent.perAssertion", "count"),
            Map.entry("central.active", "count"),
            Map.entry("central.liveReserve", "count"),
            Map.entry("central.retryReserve", "count"),
            Map.entry("central.optionalCap", "count"),
            Map.entry("central.queue", "count"),
            Map.entry("central.queuedContent", "MiB"),
            Map.entry("central.admission", "ms"),
            Map.entry("transport.frame", "MiB"),
            Map.entry("agent.prepare", "ms"),
            Map.entry("satellite.queue", "count"),
            Map.entry("satellite.queueBytes", "MiB"),
            Map.entry("satellite.batch", "count"),
            Map.entry("satellite.idlePoll", "ms"),
            Map.entry("satellite.shutdown", "ms"),
            Map.entry("transport.transfer", "ms"),
            Map.entry("transport.frameIdle", "ms"),
            Map.entry("transport.receipt", "ms"),
            Map.entry("transport.bufferedFrames", "count"),
            Map.entry("central.validate", "ms"),
            Map.entry("central.streams", "count"),
            Map.entry("central.ingressMemory", "MiB"),
            Map.entry("central.queueMemory", "MiB"),
            Map.entry("central.executionMemory", "MiB"),
            Map.entry("central.overhead", "MiB"),
            Map.entry("central.bufferPerWorker", "MiB"),
            Map.entry("central.workingSet", "MiB"),
            Map.entry("central.connections", "count"),
            Map.entry("central.fairWait", "ms"),
            Map.entry("central.lookup", "ms"),
            Map.entry("central.accessHistory", "ms"),
            Map.entry("persistence.lock", "ms"),
            Map.entry("persistence.statement", "ms"),
            Map.entry("persistence.replication", "ms"),
            Map.entry("transport.open", "ms"),
            Map.entry("transport.dispose", "ms"),
            Map.entry("transport.duplicateWindow", "ms"),
            Map.entry("central.retrySignal", "ms"),
            Map.entry("central.backlogCheck", "ms"),
            Map.entry("transport.streamWindow", "MiB"));
    private final Map<String, Integer> values;

    private AuditTiming(Map<String, Integer> supplied) {
        values = Map.copyOf(supplied);
        require(values.keySet().equals(UNITS.keySet()));
        validate();
    }

    /** Resolve the explicitly supplied release XML. A missing resource prevents startup. */
    public static AuditTiming supplied() {
        try (var input = AuditTiming.class.getResourceAsStream("/kleio-timing.xml")) {
            return read(input);
        } catch (java.io.IOException failed) {
            throw new IllegalArgumentException("Cannot read Kleio timing");
        }
    }

    /** Parse bounded deployment XML without processing external resources or echoing configuration. */
    public static AuditTiming read(InputStream input) {
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            var parser = factory.newDocumentBuilder();
            parser.setErrorHandler(new org.xml.sax.helpers.DefaultHandler());
            byte[] xml = Objects.requireNonNull(input).readNBytes(65537);
            require(xml.length <= 65536);
            var root = parser.parse(new java.io.ByteArrayInputStream(xml)).getDocumentElement();
            require(root.getTagName().equals("kleio-timing") && root.getAttributes().getLength() == 1
                    && root.getAttribute("revision").equals("001"));
            Map<String, Integer> values = new HashMap<>();
            for (Node node = root.getFirstChild(); node != null; node = node.getNextSibling()) {
                if (node.getNodeType() == Node.TEXT_NODE && node.getTextContent().isBlank()) {
                    continue;
                }
                var entry = (Element) node;
                require(entry.getTagName().equals("parameter") && entry.getAttributes().getLength() == 3
                        && !entry.hasChildNodes());
                String key = entry.getAttribute("name");
                String raw = entry.getAttribute("value");
                require(entry.getAttribute("unit").equals(UNITS.get(key)) && raw.matches("0|[1-9][0-9]{0,9}"));
                int value = Integer.parseInt(raw);
                require((value == 0) == (key.equals("satellite.highDelay") || key.equals("satellite.mandatoryDelay")));
                require(values.putIfAbsent(key, value) == null);
            }
            return new AuditTiming(values);
        } catch (Exception invalid) {
            throw new IllegalArgumentException("Invalid Kleio temporal configuration");
        }
    }

    /** Effective numeric settings in the catalogue units. The returned map is immutable. */
    public Map<String, Integer> values() { return values; }

    /** Read a validated duration in milliseconds without rounding. */
    public Duration duration(String key) {
        require("ms".equals(UNITS.get(key)));
        return Duration.ofMillis(values.get(key));
    }

    /** Return the configured byte budget, using checked conversion. */
    public long bytes(String key) {
        require("MiB".equals(UNITS.get(key)));
        return n(key) * 1048576L;
    }

    /** Build Satellite limits only after validating sibling stage and retry budgets. */
    public AuditSatellite.Limits dispatch() {
        return new AuditSatellite.Limits(values.get("satellite.queue"), values.get("satellite.batch"),
                duration("satellite.mediumDelay"), duration("agent.submission"), duration("satellite.shutdown"),
                duration("satellite.lowDelay"), duration("satellite.idlePoll"), bytes("satellite.queueBytes"), duration("agent.prepare"));
    }

    private long n(String key) { return values.get(key); }

    /** Validate nested ceilings as sums or shared caps. Never add a new budget at a failover. */
    private void validate() {
        require(n("agent.prepare") + n("satellite.lowDelay") + n("transport.transfer")
                + n("central.admission") + n("central.validate") + n("persistence.overall")
                + n("transport.receipt") <= n("agent.submission"));
        require(n("satellite.mediumDelay") <= n("satellite.lowDelay")
                && n("satellite.batch") <= n("satellite.queue") && n("satellite.queue") <= 65536
                && n("satellite.shutdown") <= n("agent.submission")
                && n("satellite.idlePoll") < n("satellite.shutdown"));
        require(n("persistence.acquire") + n("persistence.transaction") + n("persistence.commit")
                + n("persistence.cleanup") <= n("persistence.overall")
                && n("persistence.lock") <= n("persistence.statement")
                && n("persistence.statement") <= n("persistence.transaction")
                && n("persistence.replication") <= n("persistence.commit"));
        require(n("transport.open") + n("transport.frameIdle") + n("transport.dispose") <= n("transport.transfer")
                && bytes("transport.frame") <= Integer.MAX_VALUE - 128
                && n("transport.frame") * n("transport.bufferedFrames") <= n("transport.streamWindow")
                && n("transport.frame") <= n("satellite.queueBytes"));
        require(n("central.liveReserve") + n("central.retryReserve") + n("central.optionalCap") <= n("central.active")
                && n("central.active") <= n("central.connections")
                && n("central.fairWait") + n("central.retrySignal") <= n("central.admission")
                && n("central.streams") * n("transport.streamWindow") + n("central.overhead") <= n("central.ingressMemory")
                && n("central.queuedContent") + n("central.overhead") <= n("central.queueMemory")
                && n("central.active") * n("central.bufferPerWorker") <= n("central.executionMemory")
                && n("central.ingressMemory") + n("central.queueMemory") + n("central.executionMemory") <= n("central.workingSet"));
        require(n("agent.attempts") <= 100 && n("agent.perAssertion") == 1
                && n("agent.retryInitial") <= n("agent.retryCap") && n("agent.cycleInitial") <= n("agent.cycleCap")
                && n("agent.recoveryJitter") <= n("agent.cycleInitial")
                && n("agent.retryCycle") <= n("agent.escalation"));
        long delay = n("agent.retryInitial");
        long elapsed = 0;
        for (int i = 0; i < n("agent.attempts"); i++) {
            elapsed += delay + n("agent.retryJitter") + n("agent.submission");
            delay = Math.min(n("agent.retryCap"), delay * n("agent.retryFactor"));
        }
        require(elapsed <= n("agent.retryCycle"));
    }

    private static void require(boolean condition) {
        if (!condition) {
            throw new IllegalArgumentException("Inconsistent Kleio timing profile");
        }
    }
}
