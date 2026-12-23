/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Loads and validates historical epoch and cutover ledgers from one Retrieval snapshot. An INITIAL epoch must begin
 * above sequence zero; each REENTRY epoch must begin after its immediately preceding ROLLBACK boundary. Every epoch
 * must have one establishing cutover and end no later than its boundary, while cutovers must form a globally ordered
 * INITIAL/ROLLBACK/REENTRY sequence with increasing establishing epoch IDs. Missing, malformed, conflicting, or
 * ambiguous evidence fails closed with {@link LogEventDisclosureException}.
 */
final class HistoricalProvenanceEpochs {
    private static final String LOAD_EPOCHS_SQL = "SELECT epoch_id, first_storage_sequence, last_storage_sequence, "
            + "historical_row_count, historical_sha256 "
            + "FROM logging.log_event_provenance_epoch ORDER BY epoch_id";
    private static final String LOAD_CUTOVERS_SQL = "SELECT cutover_id, cutover_kind, boundary_sequence, epoch_id "
            + "FROM logging.log_event_provenance_cutover ORDER BY cutover_id";
    private static final String VERIFY_EPOCH_SQL = "SELECT epoch.historical_row_count, epoch.historical_sha256, "
            + "(SELECT count(*) FROM logging.log_event historical WHERE "
            + "historical.storage_sequence BETWEEN epoch.first_storage_sequence AND epoch.last_storage_sequence "
            + "AND historical.source_provenance = 'HISTORICAL_UNSIGNED' "
            + "AND historical.source_signature IS NULL AND historical.source_signature_format IS NULL), "
            + "logging.log_event_historical_digest(epoch.first_storage_sequence, epoch.last_storage_sequence) "
            + "FROM logging.log_event_provenance_epoch epoch WHERE epoch.epoch_id = ?";

    /**
     * Loads structurally valid epoch metadata and validates the complete cutover sequence in the caller's snapshot.
     * The caller must use one read-only repeatable-read transaction for this operation and subsequent row/digest
     * verification. A malformed epoch, a cutover not attributable to an epoch, or a boundary/order conflict is
     * rejected before any unsigned historical row can be disclosed.
     */
    List<Epoch> load(Connection connection) {
        Objects.requireNonNull(connection, "connection");
        List<Epoch> epochs = new ArrayList<>();
        Map<Long, Epoch> epochsById = new HashMap<>();
        long previousId = 0;
        long previousLastSequence = 0;
        try (PreparedStatement statement = connection.prepareStatement(LOAD_EPOCHS_SQL);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                long epochId = rows.getLong(1);
                boolean epochIdNull = rows.wasNull();
                long firstSequence = rows.getLong(2);
                boolean firstSequenceNull = rows.wasNull();
                long lastSequence = rows.getLong(3);
                boolean lastSequenceNull = rows.wasNull();
                long expectedCount = rows.getLong(4);
                boolean expectedCountNull = rows.wasNull();
                byte[] expectedDigest = rows.getBytes(5);
                boolean expectedDigestNull = rows.wasNull();
                if (epochIdNull || firstSequenceNull || lastSequenceNull || expectedCountNull || expectedDigestNull
                        || epochId <= previousId || epochId <= 0 || firstSequence <= previousLastSequence
                        || firstSequence <= 0
                        || expectedCount < 0
                        || (expectedCount == 0 && lastSequence != firstSequence - 1)
                        || (expectedCount > 0 && lastSequence < firstSequence)
                        || expectedDigest == null || expectedDigest.length != 32) {
                    throw new LogEventDisclosureException();
                }
                Epoch epoch = new Epoch(epochId, firstSequence, lastSequence, expectedCount, expectedDigest);
                epochs.add(epoch);
                epochsById.put(epochId, epoch);
                previousId = epochId;
                previousLastSequence = lastSequence;
            }
            validateCutovers(connection, epochs, epochsById);
            return List.copyOf(epochs);
        } catch (SQLException | RuntimeException unavailableOrInvalid) {
            if (unavailableOrInvalid instanceof LogEventDisclosureException disclosure) {
                throw disclosure;
            }
            throw new LogEventDisclosureException();
        }
    }

    /**
     * Enforces the complete cutover state progression and binds each establishing epoch to its strict sequence
     * interval. ROLLBACK reuses the epoch it follows; REENTRY must follow that rollback and start after its boundary.
     */
    private static void validateCutovers(Connection connection, List<Epoch> epochs, Map<Long, Epoch> epochsById)
            throws SQLException {
        Set<Long> establishingEpochIds = new HashSet<>();
        long previousCutoverId = 0;
        long previousBoundary = -1;
        long previousEpochId = 0;
        long previousEstablishingEpochId = 0;
        String previousKind = null;
        int position = 0;
        try (PreparedStatement statement = connection.prepareStatement(LOAD_CUTOVERS_SQL);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                long cutoverId = rows.getLong(1);
                boolean cutoverIdNull = rows.wasNull();
                String kind = rows.getString(2);
                long boundary = rows.getLong(3);
                boolean boundaryNull = rows.wasNull();
                long epochId = rows.getLong(4);
                boolean epochIdNull = rows.wasNull();
                if (cutoverIdNull || boundaryNull || epochIdNull || kind == null
                        || !Set.of("INITIAL", "REENTRY", "ROLLBACK").contains(kind)
                        || cutoverId <= previousCutoverId || boundary < 0 || boundary < previousBoundary
                        || !epochsById.containsKey(epochId)) {
                    throw new LogEventDisclosureException();
                }
                if (position == 0 ? !"INITIAL".equals(kind) : "INITIAL".equals(kind)) {
                    throw new LogEventDisclosureException();
                }
                if ("REENTRY".equals(kind)) {
                    if (!"ROLLBACK".equals(previousKind) || epochId <= previousEstablishingEpochId) {
                        throw new LogEventDisclosureException();
                    }
                } else if ("ROLLBACK".equals(kind)
                        && (!("INITIAL".equals(previousKind) || "REENTRY".equals(previousKind))
                        || epochId != previousEpochId)) {
                    throw new LogEventDisclosureException();
                }
                if ("INITIAL".equals(kind) || "REENTRY".equals(kind)) {
                    Epoch epoch = epochsById.get(epochId);
                    long lowerExclusive = "INITIAL".equals(kind) ? 0 : previousBoundary;
                    if (!establishingEpochIds.add(epochId) || epochId <= previousEstablishingEpochId
                            || epoch.firstSequence() <= lowerExclusive || epoch.lastSequence() > boundary) {
                        throw new LogEventDisclosureException();
                    }
                    previousEstablishingEpochId = epochId;
                }
                previousCutoverId = cutoverId;
                previousBoundary = boundary;
                previousEpochId = epochId;
                previousKind = kind;
                position++;
            }
        }
        if (position == 0 || establishingEpochIds.size() != epochs.size()) {
            throw new LogEventDisclosureException();
        }
    }

    /** Verifies the count and digest for every epoch that supplied a disclosed historical row. */
    void verifyRequired(Connection connection, List<Epoch> epochs, Set<Long> requiredEpochIds) {
        Objects.requireNonNull(connection, "connection");
        Objects.requireNonNull(epochs, "epochs");
        Objects.requireNonNull(requiredEpochIds, "requiredEpochIds");
        if (requiredEpochIds.isEmpty()) {
            return;
        }
        try (PreparedStatement statement = connection.prepareStatement(VERIFY_EPOCH_SQL)) {
            for (long requiredEpochId : requiredEpochIds) {
                Epoch expected = byEpochId(requiredEpochId, epochs);
                if (expected == null) {
                    throw new LogEventDisclosureException();
                }
                statement.setLong(1, requiredEpochId);
                try (ResultSet rows = statement.executeQuery()) {
                    if (!rows.next()) {
                        throw new LogEventDisclosureException();
                    }
                    long expectedCount = rows.getLong(1);
                    byte[] expectedDigest = rows.getBytes(2);
                    long actualCount = rows.getLong(3);
                    byte[] actualDigest = rows.getBytes(4);
                    if (!expected.matchesLedger(expectedCount, expectedDigest)
                            || !expected.matches(actualCount, actualDigest) || rows.next()) {
                        throw new LogEventDisclosureException();
                    }
                }
            }
        } catch (SQLException | RuntimeException unavailableOrInvalid) {
            if (unavailableOrInvalid instanceof LogEventDisclosureException disclosure) {
                throw disclosure;
            }
            throw new LogEventDisclosureException();
        }
    }

    /** Whether a row sequence was included in a successfully validated migration epoch. */
    static boolean contains(long storageSequence, List<Epoch> epochs) {
        return find(storageSequence, epochs) != null;
    }

    /** Finds the single structurally bounded epoch that could establish a row's historical eligibility. */
    static Epoch find(long storageSequence, List<Epoch> epochs) {
        if (storageSequence <= 0) {
            return null;
        }
        return epochs.stream().filter(epoch -> epoch.contains(storageSequence)).findFirst().orElse(null);
    }

    private static Epoch byEpochId(long epochId, List<Epoch> epochs) {
        return epochs.stream().filter(epoch -> epoch.epochId() == epochId).findFirst().orElse(null);
    }

    record Epoch(long epochId, long firstSequence, long lastSequence, long historicalRowCount, byte[] historicalDigest) {
        Epoch {
            historicalDigest = historicalDigest.clone();
        }

        private boolean contains(long sequence) {
            return sequence >= firstSequence && sequence <= lastSequence;
        }

        private boolean matches(long actualCount, byte[] actualDigest) {
            return historicalRowCount == actualCount && actualDigest != null && actualDigest.length == 32
                    && MessageDigest.isEqual(historicalDigest, actualDigest);
        }

        private boolean matchesLedger(long count, byte[] digest) {
            return historicalRowCount == count && digest != null && digest.length == 32
                    && MessageDigest.isEqual(historicalDigest, digest);
        }
    }
}
