// Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
package net.fhirfactory.harmonia.paradeigma.mesh.common;

import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.type.LogicalType;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Language-neutral version 1 inputs for offline provisioning. Values here describe
 * intended owners and routes. They cannot establish live membership or authority.
 */
public record Inputs(Deployment deployment, Workload workload, Scenario scenario) {
    public enum Kind { JAVA, PYTHON, BRIDGE }
    public enum Function { RMI, MESSAGE, NOTIFICATION }
    public enum Domain {
        AU("Audit"), AZ("Authorisation"), LG("Logging"), MT("ControlPlaneMetrics"),
        CF("ControlPlaneConfiguration"), RM("UserSpaceRMI");
        public final String label;
        Domain(String label) { this.label = label; }
    }

    public record Deployment(int schemaVersion, String id, int revision, String project,
        int memoryMiB, int cpuLimit, int capacity, int frameBudgetBytes,
        int leaseSeconds, int assessmentSeconds, Set<String> trustRefs, List<Owner> owners) {}

    /** Ordered gateways express preference. Peer lists are an unordered allow-list. */
    public record Owner(String key, Kind kind, String role, String image, String mesh,
        String management, int managementPort, String trust, List<String> peers,
        List<String> gateways, Map<Domain, Binding> bindings) {}

    /** Only Bridges declare listening sockets. Other Nodes use an empty host and zero ports. */
    public record Binding(String credential, String host, int routerPort, int wssPort) {}
    public record Workload(int schemaVersion, String id, int revision, String generator,
        Map<String, Long> seeds, int minBytes, int maxBytes, int intervalMs,
        int outstanding, int deadlineMs, List<Edge> edges) {}
    public record Edge(String subject, String source, String destination, Domain domain,
        Function function, int weight) {}
    public record Scenario(int schemaVersion, String id, int revision, String deploymentId,
        int deploymentRevision, String workloadId, int workloadRevision, long faultSeed,
        int warmupSeconds, int activeSeconds, int recoverySeconds, int sampleMs, List<Fault> faults) {}
    public enum Category { ROUTER, BRIDGE, DISCONNECT }
    public record Fault(Category category, String target, String domain, int startSeconds, int durationSeconds) {}

    private static final ObjectMapper JSON = JsonMapper.builder()
        .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
            DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES,
            DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES,
            DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES,
            DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
        .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
        .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
        .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
        .withCoercionConfig(LogicalType.Textual, config -> {
            for (var shape : List.of(CoercionInputShape.Integer, CoercionInputShape.Float, CoercionInputShape.Boolean))
                config.setCoercion(shape, CoercionAction.Fail);
        })
        .build();

    /** Reject ambiguous or excessive input without disclosing the offending bytes. */
    private static <T> T read(Path dir, String name, Class<T> type) throws IOException {
        try (var in = Files.newInputStream(dir.resolve(name + ".json"))) {
            int limit = 8 * 1024 * 1024;
            byte[] data = in.readNBytes(limit + 1);
            if (data.length > limit) throw new IOException();
            String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(data)).toString();
            return Objects.requireNonNull(JSON.readValue(text, type));
        } catch (IOException | NullPointerException e) {
            throw new IOException(name + ": invalid document, fields, encoding, size or duplicate key");
        }
    }

    /** Read all three files before allowing the renderer to create a directory. */
    public static Inputs load(Path dir) throws IOException {
        return new Inputs(read(dir, "deployment", Deployment.class), read(dir, "workload", Workload.class),
            read(dir, "scenario", Scenario.class));
    }

    /** JSON is also a valid Compose input. Sorted map keys avoid dependence on insertion order. */
    public static byte[] encode(Object value) throws IOException {
        return JSON.writerWithDefaultPrettyPrinter().writeValueAsBytes(value);
    }
}
