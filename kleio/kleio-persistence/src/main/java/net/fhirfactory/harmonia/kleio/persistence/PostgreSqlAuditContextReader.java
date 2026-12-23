/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kleio.core.AuditContextMetadata;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement.Evidence;
import net.fhirfactory.harmonia.kleio.core.AuditContextQuery;
import net.fhirfactory.harmonia.kleio.core.AuditStoreException;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetailBuilder;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.kleio.core.AuditMembership;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Reconstructs immutable Context constituents and performs metadata-only selection without loading Value bytes.
 *
 * <p>Every query is restricted to normalized Context and child tables. The returned Context fingerprint is verified
 * before metadata is exposed, so filtering cannot turn a corrupted row into an apparently valid result.</p>
 */
final class PostgreSqlAuditContextReader {
    /** Columns needed to rebuild a Context; the query deliberately names no Value table or payload column. */
    private static final String SELECT_CONTEXT_COLUMNS = "SELECT c.event_id, c.value_id, c.history_binding, c.operation_facts, c.enforcement_refs, c.corrects, c.captured_epoch_second, "
            + "c.captured_nano, c.persisted_epoch_second, c.persisted_nano, c.origin_solution, c.origin_topic, "
            + "c.origin_instance, c.detector_solution, c.detector_topic, c.detector_instance, "
            + "c.classification_topic, c.container_concept, c.container_schema, c.container_media_type, "
            + "c.content_concept, c.content_schema, c.content_media_type, c.detail_size, c.detail_language, "
            + "c.detail_height, c.detail_width, c.detail_frames, c.detail_duration, c.detail_pages, "
            + "c.detail_checksum, c.detail_checksum_algorithm, c.audit_checksum, "
            + "c.context_sha256 FROM kleio.audit_context c";

    /** Loads one Context by stable event identity. */
    private static final String SELECT_CONTEXT_SQL = SELECT_CONTEXT_COLUMNS + " WHERE c.event_id = ?";

    /** Reads one already ordered set of route hops for the selected event. */
    private static final String SELECT_ROUTE_SQL = "SELECT sequence_number, component_solution, component_topic, "
            + "component_instance FROM kleio.audit_context_route WHERE event_id = ? ORDER BY sequence_number";

    /** Reads complete requirement Topics, not a lossy pair of external compartment labels. */
    private static final String SELECT_SECURITY_SQL = "SELECT requirement_topic FROM kleio.audit_context_security "
            + "WHERE event_id = ? ORDER BY requirement_number";

    /** Reads native source Coding snapshots independently and in their original list order. */
    private static final String SELECT_SOURCE_LABEL_SQL = "SELECT coding_json FROM kleio.audit_context_source_label "
            + "WHERE event_id = ? ORDER BY label_number";

    /** Host-managed connection pool used only for the public metadata selection operation. */
    private final DataSource dataSource;

    /** Creates the reader over the host-supplied pool; retrieved records remain internally owned by Kleio. */
    PostgreSqlAuditContextReader(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
    }

    /**
     * Loads Context and all of its metadata children using a caller-owned connection.
     *
     * @param connection connection or transaction that will also select the bound Value
     * @param eventIdentifier stable Context identity
     * @return the selected Context, or null when the event identity is absent
     * @throws SQLException when a relational read fails
     * @throws AuditStoreException when child keys or required Context data are inconsistent
     */
    ContextRecord load(Connection connection, UUID eventIdentifier) throws SQLException {
        Objects.requireNonNull(connection, "connection");
        Objects.requireNonNull(eventIdentifier, "eventIdentifier");
        try (PreparedStatement statement = connection.prepareStatement(SELECT_CONTEXT_SQL)) {
            statement.setObject(1, eventIdentifier);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                ContextRecord record = readContextRow(connection, rows);
                if (rows.next()) {
                    throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
                }
                return record;
            }
        }
    }

    /**
     * Selects bounded Context metadata without issuing any statement against the Value table.
     *
     * @param query exact optional filters and required result limit
     * @return immutable selected records ordered by capture instant and stable UUID
     * @throws AuditStoreException if the database is unavailable or any selected Context fails its fingerprint
     */
    List<AuditContextMetadata> selectMetadata(AuditContextQuery query) {
        AuditContextQuery filter = Objects.requireNonNull(query, "query");
        StringBuilder sql = new StringBuilder(SELECT_CONTEXT_COLUMNS).append(" WHERE 1 = 1");
        List<SqlBinding> bindings = new ArrayList<>();
        appendCapturedTimeRange(sql, bindings, filter);
        filter.origin().ifPresent(origin -> {
            sql.append(" AND c.origin_solution = ? AND c.origin_topic = ? AND c.origin_instance = ?");
            appendComponentBindings(bindings, origin);
        });
        filter.classification().ifPresent(classification -> {
            sql.append(" AND c.classification_topic = ?");
            int index = bindings.size() + 1;
            bindings.add(statement -> statement.setString(index, classification.getCanonicalNameWithVersion()));
        });
        filter.routeHop().ifPresent(route -> {
            sql.append(" AND EXISTS (SELECT 1 FROM kleio.audit_context_route r WHERE r.event_id = c.event_id "
                    + "AND r.component_solution = ? AND r.component_topic = ? AND r.component_instance = ?)");
            appendComponentBindings(bindings, route);
        });
        filter.compartment().ifPresent(compartment -> {
            sql.append(" AND EXISTS (SELECT 1 FROM kleio.audit_context_security s WHERE s.event_id = c.event_id "
                    + "AND s.requirement_topic = ?)");
            int index = bindings.size() + 1;
            bindings.add(statement -> statement.setString(index, compartment.getCanonicalNameWithVersion()));
        });
        sql.append(" ORDER BY c.captured_epoch_second, c.captured_nano, c.event_id LIMIT ?");
        int limitIndex = bindings.size() + 1;
        bindings.add(statement -> statement.setInt(limitIndex, filter.limit()));

        try (Connection connection = dataSource.getConnection()) {
            connection.setReadOnly(true);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                bind(statement, bindings);
                try (ResultSet rows = statement.executeQuery()) {
                    List<AuditContextMetadata> result = new ArrayList<>();
                    while (rows.next()) {
                        ContextRecord record = readContextRow(connection, rows);
                        verifyIntegrity(record);
                        result.add(record.metadata());
                    }
                    return List.copyOf(result);
                }
            }
        } catch (SQLException unavailable) {
            throw new AuditStoreException(AuditStoreException.Code.STORAGE_UNAVAILABLE);
        } catch (AuditStoreException invalid) {
            throw invalid;
        } catch (RuntimeException invalid) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
    }

    /**
     * Verifies Context constituents before a metadata-only caller can observe them.
     *
     * @param record selected Context row and ordered source labels
     * @throws AuditStoreException when any fingerprinted field or child row differs
     */
    void verifyIntegrity(ContextRecord record) {
        if (!AuditContextIntegrity.matches(record.metadata(), record.sourceSecurityLabels(), record.history(), record.operation(), record.evidence(), record.contextDigest())) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
    }

    /**
     * Adds an inclusive lower and exclusive upper capture-time predicate without losing Instant nanoseconds.
     *
     * @param sql SQL builder for the Context-only selection
     * @param bindings ordered parameter callbacks associated with appended predicates
     * @param filter optional temporal selector
     */
    private static void appendCapturedTimeRange(StringBuilder sql, List<SqlBinding> bindings,
                                                AuditContextQuery filter) {
        filter.capturedFromInclusive().ifPresent(from -> {
            sql.append(" AND (c.captured_epoch_second > ? OR (c.captured_epoch_second = ? "
                    + "AND c.captured_nano >= ?))");
            int first = bindings.size() + 1;
            bindings.add(statement -> statement.setLong(first, from.getEpochSecond()));
            bindings.add(statement -> statement.setLong(first + 1, from.getEpochSecond()));
            bindings.add(statement -> statement.setInt(first + 2, from.getNano()));
        });
        filter.capturedBeforeExclusive().ifPresent(before -> {
            sql.append(" AND (c.captured_epoch_second < ? OR (c.captured_epoch_second = ? "
                    + "AND c.captured_nano < ?))");
            int first = bindings.size() + 1;
            bindings.add(statement -> statement.setLong(first, before.getEpochSecond()));
            bindings.add(statement -> statement.setLong(first + 1, before.getEpochSecond()));
            bindings.add(statement -> statement.setInt(first + 2, before.getNano()));
        });
    }

    /**
     * Executes parameter bindings in the same order used to build the SQL predicate list.
     *
     * @param statement prepared Context query
     * @param bindings one-based parameter setters in SQL construction order
     * @throws SQLException when a JDBC setter rejects a filter value
     */
    private static void bind(PreparedStatement statement, List<SqlBinding> bindings) throws SQLException {
        for (SqlBinding binding : bindings) {
            binding.bind(statement);
        }
    }

    /**
     * Maps scalar columns and their route, security and source-label child rows to one immutable Context.
     *
     * @param connection caller-owned connection used for child-row reads
     * @param rows positioned Context result row
     * @return complete Context record with its stored fingerprint and ordered source labels
     * @throws SQLException when a scalar or child row cannot be read
     * @throws AuditStoreException when a relational value cannot form a valid model constituent
     */
    private static ContextRecord readContextRow(Connection connection, ResultSet rows) throws SQLException {
        UUID eventId = rows.getObject("event_id", UUID.class);
        UUID valueId = rows.getObject("value_id", UUID.class);
        Instant capturedAt = Instant.ofEpochSecond(rows.getLong("captured_epoch_second"),
                rows.getInt("captured_nano"));
        Instant persistedAt = Instant.ofEpochSecond(rows.getLong("persisted_epoch_second"),
                rows.getInt("persisted_nano"));
        SoftwareComponentInstanceReference origin = component(rows, "origin");
        SoftwareComponentInstanceReference detector = component(rows, "detector");
        Optional<Topic> classification = Optional.ofNullable(rows.getString("classification_topic"))
                .map(Topic::fromCanonicalNameWithVersion);
        ContainerMetadata container = ContainerMetadata.of(topic(rows, "container_concept"),
                topic(rows, "container_schema"), rows.getString("container_media_type"));
        ContentDetail detail = contentDetail(rows);
        ContentMetadata content = ContentMetadata.of(topic(rows, "content_concept"),
                topic(rows, "content_schema"), rows.getString("content_media_type"), detail);
        Map<Integer, SoftwareComponentInstanceReference> route = readRoute(connection, eventId);
        SecurityMetadata security = AuditMembership.checked(readSecurity(connection, eventId));
        AuditContextMetadata metadata = new AuditContextMetadata(eventId, Optional.ofNullable(valueId), capturedAt, persistedAt,
                origin, detector, route, classification, security, container, content,
                rows.getString("audit_checksum"));
        var raw = rows.getArray("history_binding");
        if ((raw == null) == (valueId == null)) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
        var refs = rows.getArray("enforcement_refs");
        var facts = rows.getArray("operation_facts");
        AuditOperation operation = facts == null ? null : AuditOperation.decode((String[]) facts.getArray());
        if (!Objects.equals(rows.getObject("corrects", UUID.class), operation == null ? null : operation.corrects())) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
        return new ContextRecord(metadata, rows.getBytes("context_sha256"), readSourceLabels(connection, eventId),
                raw == null ? null : HistoricalEvidence.Binding.decode((String[]) raw.getArray()), operation,
                refs == null ? null : Evidence.decode((String[]) refs.getArray()));
    }

    /**
     * Rebuilds the route map by its persisted sequence key, not by component identity or insertion order.
     *
     * @param connection caller-owned connection
     * @param eventId parent Context identity
     * @return immutable-ready route map in numeric order
     * @throws SQLException when a route row cannot be read
     * @throws AuditStoreException when duplicate sequence data is observed
     */
    private static Map<Integer, SoftwareComponentInstanceReference> readRoute(Connection connection, UUID eventId)
            throws SQLException {
        TreeMap<Integer, SoftwareComponentInstanceReference> route = new TreeMap<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_ROUTE_SQL)) {
            statement.setObject(1, eventId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    int sequence = rows.getInt("sequence_number");
                    if (route.put(sequence, component(rows, "component")) != null) {
                        throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
                    }
                }
            }
        }
        return route;
    }

    /**
     * Rebuilds the complete version-qualified requirement set in its stored canonical order.
     *
     * @param connection caller-owned connection
     * @param eventId parent Context identity
     * @return all persisted requirement Topics, including exact versions
     * @throws SQLException when a security row cannot be read
     */
    private static List<Topic> readSecurity(Connection connection, UUID eventId) throws SQLException {
        List<Topic> requirements = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_SECURITY_SQL)) {
            statement.setObject(1, eventId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    requirements.add(Topic.fromCanonicalNameWithVersion(rows.getString("requirement_topic")));
                }
            }
        }
        return requirements;
    }

    /**
     * Reads source-native Coding representations separately from parcel compartments.
     *
     * @param connection caller-owned connection
     * @param eventId parent Context identity
     * @return source Coding wrapper JSON in original detail order
     * @throws SQLException when a source-label row cannot be read
     */
    private static List<String> readSourceLabels(Connection connection, UUID eventId) throws SQLException {
        List<String> labels = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_SOURCE_LABEL_SQL)) {
            statement.setObject(1, eventId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    labels.add(rows.getString("coding_json"));
                }
            }
        }
        return List.copyOf(labels);
    }

    /**
     * Reconstitutes a complete version-qualified component reference from relational identity columns.
     *
     * @param rows result row containing the component identity
     * @param prefix component column prefix (`origin`, `detector` or `component`)
     * @return reconstructed Calliope component reference
     * @throws SQLException when a component field cannot be read
     */
    private static SoftwareComponentInstanceReference component(ResultSet rows, String prefix) throws SQLException {
        return new SoftwareComponentInstanceReference(rows.getString(prefix + "_solution"),
                topic(rows, prefix + "_topic"), rows.getObject(prefix + "_instance", UUID.class));
    }

    /**
     * Parses a stored canonical Topic and fails closed if any required topic field is malformed.
     *
     * @param rows positioned database row
     * @param column exact Topic column name
     * @return complete version-qualified Topic
     * @throws SQLException when the column cannot be read
     * @throws RuntimeException when stored canonical Topic text is invalid
     */
    private static Topic topic(ResultSet rows, String column) throws SQLException {
        return Topic.fromCanonicalNameWithVersion(rows.getString(column));
    }

    /**
     * Rebuilds every optional content detail without converting missing values to zero or empty text.
     *
     * @param rows result row containing metadata detail columns
     * @return validated immutable content detail
     * @throws SQLException when a metadata column cannot be read
     * @throws RuntimeException when stored details violate the Calliope model contract
     */
    private static ContentDetail contentDetail(ResultSet rows) throws SQLException {
        ContentDetailBuilder detail = ContentDetail.builder();
        optionalLong(rows, "detail_size").ifPresent(detail::size);
        Optional.ofNullable(rows.getString("detail_language")).ifPresent(detail::language);
        optionalLong(rows, "detail_height").ifPresent(detail::height);
        optionalLong(rows, "detail_width").ifPresent(detail::width);
        optionalLong(rows, "detail_frames").ifPresent(detail::frames);
        Optional.ofNullable(rows.getString("detail_duration")).map(Duration::parse).ifPresent(detail::duration);
        optionalLong(rows, "detail_pages").ifPresent(detail::pages);
        String checksum = rows.getString("detail_checksum");
        String algorithm = rows.getString("detail_checksum_algorithm");
        if (checksum != null || algorithm != null) {
            detail.checksum(checksum, algorithm);
        }
        return detail.build();
    }

    /**
     * Distinguishes SQL NULL from the numeric value zero when rebuilding optional dimensions.
     *
     * @param rows positioned database row
     * @param column optional numeric column
     * @return empty for SQL NULL, otherwise the exact stored long
     * @throws SQLException when the column cannot be read
     */
    private static Optional<Long> optionalLong(ResultSet rows, String column) throws SQLException {
        long value = rows.getLong(column);
        return rows.wasNull() ? Optional.empty() : Optional.of(value);
    }

    /**
     * Appends the exact three-field component identity to a parameterized filter.
     *
     * @param bindings ordered SQL parameter callbacks
     * @param component component identity to match exactly
     */
    private static void appendComponentBindings(List<SqlBinding> bindings,
                                                SoftwareComponentInstanceReference component) {
        int first = bindings.size() + 1;
        bindings.add(statement -> statement.setString(first, component.solutionName()));
        bindings.add(statement -> statement.setString(first + 1,
                component.concept().getCanonicalNameWithVersion()));
        bindings.add(statement -> statement.setObject(first + 2, component.id()));
    }

    /** Checked callback used to retain SQLExceptions while constructing a dynamic, parameterized filter. */
    @FunctionalInterface
    private interface SqlBinding {
        /** Binds one positional query parameter without suppressing JDBC failure semantics. */
        void bind(PreparedStatement statement) throws SQLException;
    }

    /**
     * Exact Context row and ordered source labels loaded together for integrity verification.
     *
     * @param metadata reconstructed Context fields without payload bytes
     * @param contextDigest stored 32-byte fingerprint, defensively copied
     * @param sourceSecurityLabels source Coding wrappers in stored order
     */
    record ContextRecord(AuditContextMetadata metadata, byte[] contextDigest, List<String> sourceSecurityLabels,
                         HistoricalEvidence.Binding history, AuditOperation operation, Evidence evidence) {
        /**
         * Defensively snapshots JDBC-owned digest bytes and the ordered label list.
         *
         * @param metadata reconstructed Context fields
         * @param contextDigest stored fingerprint, or null when the row is malformed
         * @param sourceSecurityLabels source-native Coding wrappers in persisted order
         */
        ContextRecord {
            Objects.requireNonNull(metadata, "metadata");
            contextDigest = contextDigest == null ? null : contextDigest.clone();
            sourceSecurityLabels = List.copyOf(sourceSecurityLabels);
        }

        /** Prevents a caller from changing the fingerprint after verification. */
        @Override
        public byte[] contextDigest() {
            return contextDigest == null ? null : contextDigest.clone();
        }
    }
}