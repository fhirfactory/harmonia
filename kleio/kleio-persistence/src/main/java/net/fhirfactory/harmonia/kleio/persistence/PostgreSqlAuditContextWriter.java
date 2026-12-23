/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.kleio.core.AuditContextMetadata;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement.Evidence;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Writes normalized Context facts and their ordered child records on a transaction owned by the store coordinator.
 *
 * <p>The writer intentionally never commits: Context, routing, security labels and Value must become visible in the
 * same PostgreSQL transaction. The event UUID conflict path inserts no children, allowing the coordinator to read
 * and compare the already committed assertion without replacing its original route or timestamps.</p>
 */
final class PostgreSqlAuditContextWriter {
    /** Main Context insertion; its unique event key makes retries enter the read-and-compare path. */
    private static final String INSERT_CONTEXT_SQL = "INSERT INTO kleio.audit_context ("
            + "event_id, value_id, captured_epoch_second, captured_nano, persisted_epoch_second, persisted_nano, "
            + "origin_solution, origin_topic, origin_instance, "
            + "detector_solution, detector_topic, detector_instance, classification_topic, container_concept, "
            + "container_schema, container_media_type, content_concept, content_schema, content_media_type, "
            + "detail_size, detail_language, detail_height, detail_width, detail_frames, detail_duration, "
            + "detail_pages, detail_checksum, detail_checksum_algorithm, audit_checksum, "
            + "context_sha256, history_binding, operation_facts, enforcement_refs, corrects) VALUES (" + "?,".repeat(33) + "?) ON CONFLICT (event_id) DO NOTHING";

    /** Inserts each already ordered route hop under its numeric sequence key. */
    private static final String INSERT_ROUTE_SQL = "INSERT INTO kleio.audit_context_route "
            + "(event_id, sequence_number, component_solution, component_topic, component_instance) "
            + "VALUES (?, ?, ?, ?, ?)";

    /** Persists full, version-qualified security requirements rather than only their R5 projection. */
    private static final String INSERT_SECURITY_SQL = "INSERT INTO kleio.audit_context_security "
            + "(event_id, requirement_number, requirement_topic) VALUES (?, ?, ?)";

    /** Retains source Coding snapshots independently from the whole-parcel compartment set. */
    private static final String INSERT_SOURCE_LABEL_SQL = "INSERT INTO kleio.audit_context_source_label "
            + "(event_id, label_number, coding_json) VALUES (?, ?, ?)";

    /** Obtains persistence time from PostgreSQL so host clocks do not establish durable-state time. */
    private static final String DATABASE_TIME_SQL = "SELECT clock_timestamp()";


    /** Creates the stateless writer; transaction and connection lifecycle remain with the coordinator. */
    PostgreSqlAuditContextWriter() {
        // A no-state writer prevents transaction ownership from being hidden in a repository object.
    }

    /**
     * Reads the database clock within the caller's transaction for the authoritative persistence instant.
     *
     * @param connection transaction that will write the Context and Value rows
     * @return PostgreSQL's timestamp as an exact Java Instant
     * @throws SQLException when the database cannot return a timestamp
     */
    Instant databaseTime(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DATABASE_TIME_SQL);
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next() || rows.getTimestamp(1) == null) {
                throw new SQLException("PostgreSQL did not return a persistence timestamp");
            }
            return rows.getTimestamp(1).toInstant();
        }
    }

    /**
     * Converts a confirmed in-memory parcel into the payload-free relational Context record.
     *
     * @param parcel parcel with the establishing writer and persistence time already appended
     * @param detector independently authenticated component that detected capture
     * @param valueIdentifier identity selected for the separate BYTEA row
     * @return immutable Context metadata with no Content bytes
     * @throws java.util.NoSuchElementException when the parcel has no confirmed persistence time
     */
    AuditContextMetadata metadata(AuditParcel parcel, SoftwareComponentInstanceReference detector,
                                  UUID valueIdentifier) {
        Objects.requireNonNull(parcel, "parcel");
        return AuditContextIntegrity.metadata(parcel, detector, valueIdentifier);
    }

    /**
     * Inserts the Context row and all ordered child rows without committing the transaction.
     *
     * @param connection transaction also used for Value insertion
     * @param metadata immutable relational Context projection
     * @param sourceSecurityLabelJson source-native label snapshots in original order
     * @param contextDigest digest binding every Context constituent
     * @return one when a new Context was inserted, zero when the stable event identity already exists
     * @throws SQLException when any required Context constituent cannot be written
     */
    int insert(Connection connection, AuditContextMetadata metadata, List<String> sourceSecurityLabelJson,
               byte[] contextDigest, HistoricalEvidence.Binding history, AuditOperation operation, Evidence evidence) throws SQLException {
        Objects.requireNonNull(connection, "connection");
        Objects.requireNonNull(metadata, "metadata");
        List<String> labels = List.copyOf(sourceSecurityLabelJson);
        if (contextDigest == null || contextDigest.length != 32) {
            throw new IllegalArgumentException("Context fingerprint must be a SHA-256 digest");
        }
        int inserted = insertContextRow(connection, metadata, contextDigest, history, operation, evidence);
        if (inserted == 1) {
            insertRoute(connection, metadata);
            insertSecurity(connection, metadata);
            insertSourceLabels(connection, metadata.identifier(), labels);
        }
        return inserted;
    }

    /**
     * Binds scalar Context columns in schema order and preserves both Instants as exact seconds/nanoseconds.
     *
     * <p>This method inserts no child rows or Value and never commits. The coordinator uses its returned insert count
     * to decide whether to append constituents or reconcile the already established UUID.</p>
     *
     * @param connection coordinator-owned transaction
     * @param metadata payload-free immutable Context projection
     * @param contextDigest fingerprint over this projection and its child snapshots
     * @return inserted row count from the stable-identity upsert
     * @throws SQLException when PostgreSQL rejects the scalar Context insertion
     */
    private static int insertContextRow(Connection connection, AuditContextMetadata metadata, byte[] contextDigest,
                                        HistoricalEvidence.Binding history, AuditOperation operation, Evidence evidence)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_CONTEXT_SQL)) {
            int index = 1;
            statement.setObject(index++, metadata.identifier());
            statement.setObject(index++, metadata.valueIdentifier().orElse(null));
            statement.setLong(index++, metadata.timeCaptured().getEpochSecond());
            statement.setInt(index++, metadata.timeCaptured().getNano());
            statement.setLong(index++, metadata.timePersisted().getEpochSecond());
            statement.setInt(index++, metadata.timePersisted().getNano());
            bindComponent(statement, index, metadata.origin());
            index += 3;
            bindComponent(statement, index, metadata.detector());
            index += 3;
            setNullableString(statement, index++, metadata.classification()
                    .map(Topic::getCanonicalNameWithVersion));
            statement.setString(index++, metadata.containerMetadata().getContainerConcept().getCanonicalNameWithVersion());
            statement.setString(index++, metadata.containerMetadata().getContainerSchema().getCanonicalNameWithVersion());
            statement.setString(index++, metadata.containerMetadata().getContainerMediaType());
            ContentMetadata content = metadata.contentMetadata();
            statement.setString(index++, content.getContentConcept().getCanonicalNameWithVersion());
            statement.setString(index++, content.getContentSchema().getCanonicalNameWithVersion());
            statement.setString(index++, content.getContentMediaType());
            ContentDetail detail = content.getContentDetail();
            setNullableLong(statement, index++, detail.getSize());
            setNullableString(statement, index++, detail.getLanguage());
            setNullableLong(statement, index++, detail.getHeight());
            setNullableLong(statement, index++, detail.getWidth());
            setNullableLong(statement, index++, detail.getFrames());
            setNullableString(statement, index++, detail.getDuration().map(Object::toString));
            setNullableLong(statement, index++, detail.getPages());
            setNullableString(statement, index++, detail.getChecksum());
            setNullableString(statement, index++, detail.getChecksumAlgorithm());
            statement.setString(index++, metadata.auditChecksum());
            statement.setBytes(index++, contextDigest.clone());
            statement.setArray(index++, history == null ? null
                    : connection.createArrayOf("text", history.fields().toArray()));
            statement.setArray(index++, operation == null ? null
                    : connection.createArrayOf("text", operation.fields().toArray()));
            statement.setArray(index++, evidence == null ? null
                    : connection.createArrayOf("text", evidence.fields().toArray()));
            statement.setObject(index, operation == null ? null : operation.corrects());
            return statement.executeUpdate();
        }
    }

    /**
     * Writes every route hop in ascending numeric order; equal components at different hop numbers remain distinct.
     *
     * @param connection transaction containing the parent Context
     * @param metadata Context with its complete established route
     * @throws SQLException when a route constituent cannot be inserted
     */
    private static void insertRoute(Connection connection, AuditContextMetadata metadata) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_ROUTE_SQL)) {
            for (Map.Entry<Integer, SoftwareComponentInstanceReference> hop : metadata.routing().entrySet()) {
                statement.setObject(1, metadata.identifier());
                statement.setInt(2, hop.getKey());
                bindComponent(statement, 3, hop.getValue());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Incomplete audit Context child insertion");
                }
            }
        }
    }

    /**
     * Writes complete version-qualified requirement Topics in canonical order for stable reconstruction.
     *
     * @param connection transaction containing the parent Context
     * @param metadata Context with mandatory Audit and any approved optional compartment requirements
     * @throws SQLException when a requirement row cannot be inserted
     */
    private static void insertSecurity(Connection connection, AuditContextMetadata metadata) throws SQLException {
        List<Topic> requirements = metadata.securityMetadata().getRequirements().stream()
                .sorted(java.util.Comparator.comparing(Topic::getCanonicalNameWithVersion)).toList();
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SECURITY_SQL)) {
            for (int index = 0; index < requirements.size(); index++) {
                statement.setObject(1, metadata.identifier());
                statement.setInt(2, index);
                statement.setString(3, requirements.get(index).getCanonicalNameWithVersion());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Incomplete audit Context child insertion");
                }
            }
        }
    }

    /**
     * Persists source-native Coding wrappers separately from whole-parcel Topic requirements.
     *
     * @param connection transaction containing the parent Context
     * @param eventIdentifier parent Context identity
     * @param labels HAPI-encoded wrappers in the source Resource's original security-label order
     * @throws SQLException when a JSON value is invalid or cannot be inserted
     */
    private static void insertSourceLabels(Connection connection, UUID eventIdentifier, List<String> labels)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SOURCE_LABEL_SQL)) {
            for (int index = 0; index < labels.size(); index++) {
                statement.setObject(1, eventIdentifier);
                statement.setInt(2, index);
                statement.setObject(3, labels.get(index), Types.OTHER);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Incomplete audit Context child insertion");
                }
            }
        }
    }

    /**
     * Binds the three-part logical identity without normalizing its case-sensitive namespace or Topic version.
     *
     * @param statement prepared statement receiving component columns
     * @param start index of the solution-name column
     * @param component complete version-qualified component instance
     * @throws SQLException when the driver cannot bind a component field
     */
    private static void bindComponent(PreparedStatement statement, int start,
                                      SoftwareComponentInstanceReference component) throws SQLException {
        statement.setString(start, component.solutionName());
        statement.setString(start + 1, component.concept().getCanonicalNameWithVersion());
        statement.setObject(start + 2, component.id());
    }

    /**
     * Binds optional numeric metadata without conflating absence with zero.
     *
     * @param statement prepared statement receiving the value
     * @param index one-based JDBC parameter index
     * @param value optional numeric constituent
     * @throws SQLException when the driver cannot bind the field
     */
    private static void setNullableLong(PreparedStatement statement, int index, Optional<Long> value)
            throws SQLException {
        if (value.isPresent()) {
            statement.setLong(index, value.orElseThrow());
        } else {
            statement.setNull(index, Types.BIGINT);
        }
    }

    /**
     * Binds optional text while retaining absence as SQL NULL rather than an empty string.
     *
     * @param statement prepared statement receiving the value
     * @param index one-based JDBC parameter index
     * @param value optional text constituent
     * @throws SQLException when the driver cannot bind the field
     */
    private static void setNullableString(PreparedStatement statement, int index, Optional<String> value)
            throws SQLException {
        if (value.isPresent()) {
            statement.setString(index, value.orElseThrow());
        } else {
            statement.setNull(index, Types.VARCHAR);
        }
    }
}