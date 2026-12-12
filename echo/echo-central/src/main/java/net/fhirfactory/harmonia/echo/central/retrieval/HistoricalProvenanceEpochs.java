/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.echo.central.retrieval;

import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Loads historical epoch metadata and validates the exact epochs used by one Retrieval snapshot. */
final class HistoricalProvenanceEpochs {
    private static final String LOAD_EPOCHS_SQL = "SELECT epoch_id, first_storage_sequence, last_storage_sequence, "
            + "historical_row_count, historical_sha256, EXISTS (SELECT 1 "
            + "FROM logging.log_event_provenance_cutover cutover WHERE cutover.epoch_id = epoch.epoch_id "
            + "AND cutover.cutover_kind IN ('INITIAL', 'REENTRY')) "
            + "FROM logging.log_event_provenance_epoch epoch ORDER BY epoch_id";
    private static final String VERIFY_EPOCH_SQL = "SELECT epoch.historical_row_count, epoch.historical_sha256, "
            + "(SELECT count(*) FROM logging.log_event historical WHERE "
            + "historical.storage_sequence BETWEEN epoch.first_storage_sequence AND epoch.last_storage_sequence "
            + "AND historical.source_provenance = 'HISTORICAL_UNSIGNED' "
            + "AND historical.source_signature IS NULL AND historical.source_signature_format IS NULL), "
            + "logging.log_event_historical_digest(epoch.first_storage_sequence, epoch.last_storage_sequence) "
            + "FROM logging.log_event_provenance_epoch epoch WHERE epoch.epoch_id = ?";

    /** Loads structurally valid epoch metadata without treating its digest as verified evidence. */
    List<Epoch> load(Connection connection) {
        Objects.requireNonNull(connection, "connection");
        List<Epoch> epochs = new ArrayList<>();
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
                boolean hasEstablishingCutover = rows.getBoolean(6);
                boolean hasEstablishingCutoverNull = rows.wasNull();
                if (epochIdNull || firstSequenceNull || lastSequenceNull || expectedCountNull || expectedDigestNull
                        || hasEstablishingCutoverNull || !hasEstablishingCutover
                        || epochId <= previousId || firstSequence <= previousLastSequence
                        || expectedCount < 0
                        || (expectedCount == 0 && lastSequence != firstSequence - 1)
                        || (expectedCount > 0 && lastSequence < firstSequence)
                        || expectedDigest == null || expectedDigest.length != 32) {
                    throw new LogEventDisclosureException();
                }
                epochs.add(new Epoch(epochId, firstSequence, lastSequence, expectedCount, expectedDigest));
                previousId = epochId;
                previousLastSequence = lastSequence;
            }
            return List.copyOf(epochs);
        } catch (SQLException | RuntimeException unavailableOrInvalid) {
            if (unavailableOrInvalid instanceof LogEventDisclosureException disclosure) {
                throw disclosure;
            }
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
