/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.kleio.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kleio.core.AuditContextMetadata;
import net.fhirfactory.harmonia.kleio.core.AuditContextQuery;
import net.fhirfactory.harmonia.kleio.core.AuditEventStore;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult.FailureCode;
import net.fhirfactory.harmonia.kleio.core.AuditStoreException;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import net.fhirfactory.harmonia.kleio.fhir.FhirAuditEventDocument;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Coordinates atomic Context/Value establishment and exact replay reconciliation for Kleio's PostgreSQL boundary.
 *
 * <p>This class owns transaction boundaries and public persistence outcomes; {@link PostgreSqlAuditContextWriter},
 * {@link PostgreSqlAuditContextReader} and {@link PostgreSqlAuditValueStore} own their respective relational
 * representations. The coordinator never persists an AuditEvent JSON copy: it stores Context plus one BYTEA Value,
 * and asks {@link AuditEventMapper} to reconstruct native R5 only after integrity checks succeed.</p>
 *
 * <p>A commit exception is indeterminate, not a rejection. Exact retry reads the stable identity, validates both
 * fingerprints and the complete assertion/detector before reporting the previously committed result. All writes
 * use one caller-owned transaction and the establishing Kleio hop is appended only to the returned candidate.</p>
 *
 * <p>The startup byte limit is operational configuration. Zero permits all values supported by the JVM and database.
 * A positive limit rejects a new oversized capture before a write transaction; an existing UUID is first reconciled
 * read-only so a limit change cannot invalidate a previously confirmed commit.</p>
 */
public final class PostgreSqlAuditEventStore implements AuditEventStore {

    /** Host-managed connection pool; no connection survives a store operation. */
    private final DataSource dataSource;

    /** Kleio instance appended only after the database confirms a new durable establishment. */
    private final SoftwareComponentInstanceReference kleioInstance;

    /** Native R5 projection used only for validation/reconstruction, never as a persisted duplicate. */
    private final AuditEventMapper mapper;

    /** Relational Context writer sharing the coordinator's transaction. */
    private final PostgreSqlAuditContextWriter contextWriter;

    /** Metadata-only Context reader; it never consults the Value store. */
    private final PostgreSqlAuditContextReader contextReader;

    /** Exact BYTEA Value access sharing the same transaction as Context. */
    private final PostgreSqlAuditValueStore valueStore;

    /** Validated startup policy for new Values; exact existing replays are reconciled read-only before enforcement. */
    private final KleioPersistenceStartupConfiguration startupConfiguration;

    /**
     * Creates the transaction coordinator over the host-supplied Kleio PostgreSQL data source.
     *
     * @param dataSource host-managed connection pool configured for the Kleio schema
     * @param kleioInstance identity appended as the final route hop only for a newly confirmed establishment
     * @param mapper native R5 mapper used for transient projection and reconstruction checks
     * @throws IllegalStateException when the module startup XML is missing or invalid
     */
    public PostgreSqlAuditEventStore(DataSource dataSource, SoftwareComponentInstanceReference kleioInstance,
                                     AuditEventMapper mapper) {
        this(dataSource, kleioInstance, mapper, KleioPersistenceStartupConfiguration.loadDefault());
    }

    /**
     * Creates the transaction coordinator with a host-parsed startup configuration.
     *
     * @param dataSource host-managed connection pool configured for the Kleio schema
     * @param kleioInstance identity appended as the final route hop only for a newly confirmed establishment
     * @param mapper native R5 mapper used for transient projection and reconstruction checks
     * @param startupConfiguration validated operational byte limit; zero means no additional application cap
     * @throws NullPointerException when a required collaborator or configuration is absent
     */
    public PostgreSqlAuditEventStore(DataSource dataSource, SoftwareComponentInstanceReference kleioInstance,
                                     AuditEventMapper mapper,
                                     KleioPersistenceStartupConfiguration startupConfiguration) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
        this.kleioInstance = Objects.requireNonNull(kleioInstance, "kleioInstance");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
        this.startupConfiguration = Objects.requireNonNull(startupConfiguration, "startupConfiguration");
        this.contextWriter = new PostgreSqlAuditContextWriter();
        this.contextReader = new PostgreSqlAuditContextReader(dataSource);
        this.valueStore = new PostgreSqlAuditValueStore();
    }

    /**
     * Establishes or reconciles one immutable assertion and its explicit detector in one transaction.
     *
     * <p>Unverified references are withheld before acquiring a connection. A configured size rejection performs
     * read-only replay reconciliation first so a lowered operational limit cannot invalidate an earlier exact commit.
     * Inline Value bytes, all Context constituents and their mutual binding are committed atomically. A commit
     * exception is always unconfirmed; only an exact later read can reconcile it.</p>
     *
     * @param assertion immutable captured source assertion with no persistence time
     * @param detector independently authenticated component that detected capture
     * @return committed result, unconfirmed evidence/commit outcome, or definitive rejection
     * @implNote A positive configured size rejection occurs before any write; an existing UUID may require a
     * read-only verification first. The explicit failure prevents callers treating mandatory evidence as accepted.
     * @throws NullPointerException when either required input is absent
     */
    @Override
    public AuditPersistenceResult establish(AuditParcel assertion, SoftwareComponentInstanceReference detector) {
        AuditParcel source = Objects.requireNonNull(assertion, "assertion");
        SoftwareComponentInstanceReference captureDetector = Objects.requireNonNull(detector, "detector");
        UUID identifier = source.getIdentifier();
        if (source.getTimePersisted().isPresent()) {
            return AuditPersistenceResult.rejected(identifier, FailureCode.INVALID_ASSERTION);
        }
        Content content = source.getInformation().getContent();
        if (!content.isInline()) {
            return AuditPersistenceResult.unresolved(identifier, FailureCode.SOURCE_EVIDENCE_UNVERIFIED);
        }
        int contentByteLength = content.getInlineByteLength().orElseThrow();
        if (!startupConfiguration.allowsInlineContentBytes(contentByteLength)) {
            return reconcileExistingBeforeSizeRejection(source, captureDetector)
                    .orElseGet(() -> AuditPersistenceResult.rejected(identifier,
                            FailureCode.CONTENT_SIZE_LIMIT_EXCEEDED));
        }

        Connection connection = null;
        boolean transactionStarted = false;
        boolean commitAttempted = false;
        boolean reconciliationRequired = false;
        try {
            connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            transactionStarted = true;
            Instant persistedAt = contextWriter.databaseTime(connection);
            AuditParcel candidate = source.established(persistedAt, kleioInstance);
            FhirAuditEventDocument nativeProjection = mapper.map(candidate, captureDetector);
            UUID valueIdentifier = UUID.randomUUID();
            AuditContextMetadata metadata = contextWriter.metadata(candidate, captureDetector, valueIdentifier);
            byte[] contextDigest = AuditContextIntegrity.digest(metadata,
                    nativeProjection.getSourceSecurityLabelJson());
            int inserted = contextWriter.insert(connection, metadata,
                    nativeProjection.getSourceSecurityLabelJson(), contextDigest);
            if (inserted == 1) {
                valueStore.insert(connection, valueIdentifier, candidate.getIdentifier(),
                        content.getData().orElseThrow());
                commitAttempted = true;
                connection.commit();
                return AuditPersistenceResult.committed(candidate);
            }
            if (inserted != 0) {
                if (!rollback(connection)) {
                    return AuditPersistenceResult.unresolved(identifier, FailureCode.STORAGE_FAILURE);
                }
                return AuditPersistenceResult.rejected(identifier, FailureCode.STORAGE_FAILURE);
            }

            reconciliationRequired = true;
            StoredRecord stored = readRecord(connection, identifier);
            if (stored == null) {
                rollback(connection);
                return AuditPersistenceResult.unresolved(identifier, FailureCode.STORAGE_FAILURE);
            }
            AuditParcel existing;
            try {
                existing = verifiedParcel(stored);
            } catch (AuditStoreException corrupt) {
                rollback(connection);
                return AuditPersistenceResult.unresolved(identifier, FailureCode.STORAGE_FAILURE);
            }
            // This rollback only releases the conflict transaction; the matched record was committed previously.
            rollback(connection);
            if (!existing.sameAssertion(source)
                    || !sameComponent(stored.context().metadata().detector(), captureDetector)) {
                return AuditPersistenceResult.rejected(identifier, FailureCode.CONFLICTING_ASSERTION);
            }
            return AuditPersistenceResult.committed(existing);
        } catch (SQLException unavailable) {
            if (commitAttempted) {
                return AuditPersistenceResult.unresolved(identifier, FailureCode.COMMIT_OUTCOME_UNCERTAIN);
            }
            if (reconciliationRequired) {
                return AuditPersistenceResult.unresolved(identifier, FailureCode.STORAGE_FAILURE);
            }
            if (transactionStarted) {
                if (!rollback(connection)) {
                    return AuditPersistenceResult.unresolved(identifier, FailureCode.STORAGE_FAILURE);
                }
            }
            return AuditPersistenceResult.rejected(identifier, FailureCode.STORAGE_FAILURE);
        } catch (RuntimeException invalid) {
            if (commitAttempted) {
                return AuditPersistenceResult.unresolved(identifier, FailureCode.COMMIT_OUTCOME_UNCERTAIN);
            }
            if (reconciliationRequired) {
                return AuditPersistenceResult.unresolved(identifier, FailureCode.STORAGE_FAILURE);
            }
            if (transactionStarted) {
                if (!rollback(connection)) {
                    return AuditPersistenceResult.unresolved(identifier, FailureCode.STORAGE_FAILURE);
                }
            }
            return AuditPersistenceResult.rejected(identifier, FailureCode.INVALID_ASSERTION);
        } finally {
            close(connection);
        }
    }

    /**
     * Retrieves the exact committed assertion and verifies Context, Value and their binding before reconstruction.
     *
     * @param identifier stable event identity
     * @return the committed parcel, or empty only when no Context row exists
     * @throws AuditStoreException when storage is unavailable or any persisted constituent fails integrity checks;
     *         corruption is never reported as absence
     */
    @Override
    public Optional<AuditParcel> retrieve(UUID identifier) {
        UUID key = Objects.requireNonNull(identifier, "identifier");
        try (Connection connection = dataSource.getConnection()) {
            connection.setReadOnly(true);
            StoredRecord row = readRecord(connection, key);
            return row == null ? Optional.empty() : Optional.of(verifiedParcel(row));
        } catch (SQLException unavailable) {
            throw new AuditStoreException(AuditStoreException.Code.STORAGE_UNAVAILABLE);
        } catch (AuditStoreException corrupt) {
            throw corrupt;
        } catch (RuntimeException corrupt) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
    }

    /**
     * Reconstructs a complete native R5 event from verified Context and exact Value bytes.
     *
     * @param identifier stable event identity
     * @return transient compact R5 JSON with original payload octets encoded as base64Binary, or empty when absent
     * @throws AuditStoreException when storage is unavailable or reconstruction detects corruption
     */
    public Optional<String> retrieveNativeAuditEvent(UUID identifier) {
        UUID key = Objects.requireNonNull(identifier, "identifier");
        try (Connection connection = dataSource.getConnection()) {
            connection.setReadOnly(true);
            StoredRecord row = readRecord(connection, key);
            if (row == null) {
                return Optional.empty();
            }
            AuditParcel parcel = verifiedParcel(row);
            return Optional.of(mapper.map(parcel, row.context().metadata().detector()).getAuditEventJson());
        } catch (SQLException unavailable) {
            throw new AuditStoreException(AuditStoreException.Code.STORAGE_UNAVAILABLE);
        } catch (AuditStoreException corrupt) {
            throw corrupt;
        } catch (RuntimeException corrupt) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
    }

    /**
     * Selects Context metadata without reading captured Value bytes.
     *
     * @param query exact optional metadata filters and a bounded result limit
     * @return immutable matching Context metadata in capture-time order
     * @throws AuditStoreException when storage is unavailable or a selected Context fails its integrity fingerprint
     */
    @Override
    public List<AuditContextMetadata> selectMetadata(AuditContextQuery query) {
        return contextReader.selectMetadata(query);
    }


    /**
     * Loads Context then its bound Value and validates both integrity fingerprints before exposing either one.
     *
     * @param connection caller-owned transaction or read connection
     * @param identifier stable event identity
     * @return complete internal record, or null when no Context row exists
     * @throws SQLException when a database operation fails
     * @throws AuditStoreException when the Context/Value identity, multiplicity, or digest is inconsistent
     */
    private StoredRecord readRecord(Connection connection, UUID identifier) throws SQLException {
        PostgreSqlAuditContextReader.ContextRecord context = contextReader.load(connection, identifier);
        if (context == null) {
            return null;
        }
        contextReader.verifyIntegrity(context);
        PostgreSqlAuditValueStore.ValueRecord value = valueStore.find(connection, identifier)
                .orElseThrow(() -> new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD));
        if (!identifier.equals(context.metadata().identifier())
                || !context.metadata().valueIdentifier().equals(value.valueIdentifier())
                || !identifier.equals(value.eventIdentifier()) || !valueStore.matchesDigest(value)) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
        return new StoredRecord(context, value);
    }

    /**
     * Reconciles a possible prior commit before applying a newly configured size ceiling to a retry.
     *
     * <p>This path is strictly read-only. Exact complete assertion and detector match returns the original committed
     * parcel; a changed assertion remains a conflict. An absent row allows the caller to return the explicit size
     * failure. Storage ambiguity never falls through as if no committed record existed.</p>
     *
     * @param source unestablished retry candidate
     * @param detector independently authenticated detector for this retry
     * @return the existing commit, conflict, or unresolved storage result; empty only when no Context exists
     */
    private Optional<AuditPersistenceResult> reconcileExistingBeforeSizeRejection(
            AuditParcel source, SoftwareComponentInstanceReference detector) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setReadOnly(true);
            StoredRecord stored = readRecord(connection, source.getIdentifier());
            if (stored == null) {
                return Optional.empty();
            }
            AuditParcel existing = verifiedParcel(stored);
            if (!existing.sameAssertion(source)
                    || !sameComponent(stored.context().metadata().detector(), detector)) {
                return Optional.of(AuditPersistenceResult.rejected(source.getIdentifier(),
                        FailureCode.CONFLICTING_ASSERTION));
            }
            return Optional.of(AuditPersistenceResult.committed(existing));
        } catch (SQLException unavailable) {
            return Optional.of(AuditPersistenceResult.unresolved(source.getIdentifier(), FailureCode.STORAGE_FAILURE));
        } catch (AuditStoreException corrupt) {
            return Optional.of(AuditPersistenceResult.unresolved(source.getIdentifier(), FailureCode.STORAGE_FAILURE));
        } catch (RuntimeException invalid) {
            return Optional.of(AuditPersistenceResult.unresolved(source.getIdentifier(), FailureCode.STORAGE_FAILURE));
        }
    }

    /**
     * Reconstitutes an immutable parcel only after its exact bytes and all persisted Context facts are verified.
     *
     * <p>The writer is recovered from the last numeric route hop; it is not substituted for the separately stored
     * detector. Source FHIR security labels are re-derived from the payload and compared with their separate rows.</p>
     *
     * @param stored Context and Value record whose hashes and identity were checked by {@link #readRecord}
     * @return exact established source parcel
     * @throws AuditStoreException when the route, checksum, or preserved source labels disagree
     */
    private AuditParcel verifiedParcel(StoredRecord stored) {
        AuditContextMetadata metadata = stored.context().metadata();
        byte[] contentBytes = stored.value().contentBytes();
        if (!metadata.auditChecksum().equals(AuditParcelContent.checksum(contentBytes))) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
        AuditParcelContent information = AuditParcelContent.of(metadata.containerMetadata(), metadata.contentMetadata(),
                Content.inline(contentBytes), metadata.auditChecksum());
        if (metadata.routing().isEmpty()) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
        TreeMap<Integer, SoftwareComponentInstanceReference> priorRoute = new TreeMap<>(metadata.routing());
        Map.Entry<Integer, SoftwareComponentInstanceReference> writer = priorRoute.pollLastEntry();
        AuditParcel parcel = AuditParcel.captured(metadata.identifier(), metadata.timeCaptured(), metadata.origin(),
                priorRoute, metadata.classification().orElse(null), metadata.securityMetadata(), information)
                .established(metadata.timePersisted(), writer.getValue());
        if (!parcel.getRouting().equals(metadata.routing())
                || !mapper.map(parcel, metadata.detector()).getSourceSecurityLabelJson()
                .equals(stored.context().sourceSecurityLabels())) {
            throw new AuditStoreException(AuditStoreException.Code.CORRUPT_RECORD);
        }
        return parcel;
    }
    /** Compares two complete versioned component identities for replay detector matching. */
    private static boolean sameComponent(SoftwareComponentInstanceReference first,
                                         SoftwareComponentInstanceReference second) {
        return first.toCanonicalString().equals(second.toCanonicalString());
    }

    /**
     * Aborts the open transaction without converting rollback failure into an assumed non-commit.
     *
     * @param connection connection with an uncommitted transaction
     * @return true only when PostgreSQL positively acknowledged rollback
     * @throws NullPointerException when no connection exists to roll back
     */
    private static boolean rollback(Connection connection) {
        try {
            connection.rollback();
            return true;
        } catch (SQLException unavailable) {
            return false;
        }
    }

    /**
     * Closes a connection on every exit path; after commit, close failure cannot undo the confirmed result.
     *
     * @param connection transaction connection, or null when acquisition failed
     */
    private static void close(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // Closing after a confirmed commit cannot reverse the durable result.
            }
        }
    }

    /**
     * Immutable pair selected in one read transaction; constituent repositories already defend their arrays.
     *
     * @param context complete selected Context facts and source labels
     * @param value exact bound Value row and its independent digest
     */
    private record StoredRecord(PostgreSqlAuditContextReader.ContextRecord context,
                                PostgreSqlAuditValueStore.ValueRecord value) {
        /** Rejects an incomplete pair before reconciliation or reconstruction. */
        private StoredRecord {
            Objects.requireNonNull(context, "context");
            Objects.requireNonNull(value, "value");
        }
    }
}