-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
-- Run from a primary session after restore with the retained baseline; uses a temporary reference table, no persistent DDL.
\set ON_ERROR_STOP on
\if :{?expected_ledger_sha256}
\else
\echo 'expected_ledger_sha256 is required'
DO $missing_baseline$
BEGIN
    RAISE EXCEPTION 'expected_ledger_sha256 is required';
END
$missing_baseline$;
\endif

SELECT set_config('harmonia.expected_ledger_sha256', :'expected_ledger_sha256', false) AS expected_baseline \gset

DO $restore$
DECLARE
    expected_ledger TEXT := current_setting('harmonia.expected_ledger_sha256');
    actual_ledger TEXT;
    latest_kind TEXT;
    latest_boundary BIGINT;
    constraint_definition TEXT;
    expected_constraint_definition TEXT;
BEGIN
    IF expected_ledger !~ '^[0-9a-fA-F]{64}$' THEN
        RAISE EXCEPTION 'expected provenance ledger baseline is malformed';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM logging.log_event_provenance_epoch)
       OR NOT EXISTS (SELECT 1 FROM logging.log_event_provenance_cutover) THEN
        RAISE EXCEPTION 'restored provenance ledger is empty';
    END IF;

    IF EXISTS (
        SELECT 1 FROM logging.log_event_provenance_epoch epoch
         WHERE epoch.historical_row_count <> (
                   SELECT count(*) FROM logging.log_event event
                    WHERE event.storage_sequence BETWEEN epoch.first_storage_sequence
                                                     AND epoch.last_storage_sequence
                      AND event.source_provenance = 'HISTORICAL_UNSIGNED'
                      AND event.source_signature IS NULL AND event.source_signature_format IS NULL)
            OR epoch.historical_sha256 IS DISTINCT FROM logging.log_event_historical_digest(
                   epoch.first_storage_sequence, epoch.last_storage_sequence)
            OR epoch.epoch_id <= 0
            OR epoch.first_storage_sequence <= 0
            OR epoch.historical_row_count < 0
            OR (epoch.historical_row_count = 0
                AND epoch.last_storage_sequence <> epoch.first_storage_sequence - 1)
            OR (epoch.historical_row_count > 0
                AND epoch.last_storage_sequence < epoch.first_storage_sequence)
    ) THEN
        RAISE EXCEPTION 'restored provenance epoch is missing, malformed, or changed';
    END IF;

    IF EXISTS (
        SELECT 1 FROM logging.log_event_provenance_cutover cutover
         WHERE cutover.cutover_id <= 0
            OR cutover.cutover_kind IS NULL
            OR cutover.cutover_kind NOT IN ('INITIAL', 'REENTRY', 'ROLLBACK')
            OR cutover.boundary_sequence IS NULL
            OR cutover.boundary_sequence < 0
            OR cutover.epoch_id IS NULL
            OR cutover.epoch_id <= 0
            OR NOT EXISTS (SELECT 1 FROM logging.log_event_provenance_epoch epoch
                            WHERE epoch.epoch_id = cutover.epoch_id)
    ) THEN
        RAISE EXCEPTION 'restored cutover contains missing or invalid fields';
    END IF;

    IF EXISTS (
        SELECT 1 FROM logging.log_event event
         WHERE event.source_provenance IS NULL
            OR event.source_provenance NOT IN ('SIGNED', 'HISTORICAL_UNSIGNED')
            OR (event.source_provenance = 'SIGNED'
                AND (event.source_signature IS NULL OR octet_length(event.source_signature) <> 64
                     OR event.source_signature_format IS NULL OR event.source_signature_format NOT IN (2, 3)
                     OR (event.source_signature_format = 2 AND event.correlation_id IS NULL)
                     OR (event.source_signature_format = 3 AND event.correlation_id IS NOT NULL)))
            OR (event.source_provenance = 'HISTORICAL_UNSIGNED'
                AND (event.source_signature IS NOT NULL OR event.source_signature_format IS NOT NULL))
            OR (event.source_provenance = 'HISTORICAL_UNSIGNED'
                AND NOT EXISTS (
                    SELECT 1 FROM logging.log_event_provenance_epoch epoch
                     WHERE event.storage_sequence BETWEEN epoch.first_storage_sequence
                                                      AND epoch.last_storage_sequence))
    ) THEN
        RAISE EXCEPTION 'restored event provenance is unclassified, uncovered, or inconsistent';
    END IF;

    IF EXISTS (
        SELECT 1
          FROM (SELECT epoch_id, first_storage_sequence, last_storage_sequence,
                       lag(last_storage_sequence) OVER (ORDER BY epoch_id) AS previous_last
                  FROM logging.log_event_provenance_epoch) ordered_epochs
         WHERE ordered_epochs.previous_last IS NOT NULL
           AND ordered_epochs.first_storage_sequence <= ordered_epochs.previous_last
    ) THEN
        RAISE EXCEPTION 'restored provenance epochs overlap';
    END IF;

    IF EXISTS (
        SELECT 1
          FROM (SELECT cutover_kind, boundary_sequence, epoch_id,
                       row_number() OVER (ORDER BY cutover_id) AS position,
                       lag(cutover_kind) OVER (ORDER BY cutover_id) AS previous_kind,
                       lag(boundary_sequence) OVER (ORDER BY cutover_id) AS previous_boundary,
                       lag(epoch_id) OVER (ORDER BY cutover_id) AS previous_epoch
                  FROM logging.log_event_provenance_cutover) ordered_cutovers
         WHERE (ordered_cutovers.position = 1 AND ordered_cutovers.cutover_kind <> 'INITIAL')
            OR (ordered_cutovers.position > 1 AND (
                   ordered_cutovers.cutover_kind = 'INITIAL'
                OR (ordered_cutovers.cutover_kind = 'REENTRY'
                    AND ordered_cutovers.previous_kind <> 'ROLLBACK')
                OR (ordered_cutovers.cutover_kind = 'ROLLBACK'
                    AND (ordered_cutovers.previous_kind NOT IN ('INITIAL', 'REENTRY')
                         OR ordered_cutovers.epoch_id IS DISTINCT FROM ordered_cutovers.previous_epoch))
                OR ordered_cutovers.boundary_sequence < ordered_cutovers.previous_boundary))
    ) THEN
        RAISE EXCEPTION 'restored provenance cutover history is structurally invalid';
    END IF;

    IF EXISTS (
        WITH establishing AS (
            SELECT cutover.cutover_id, cutover.cutover_kind, cutover.boundary_sequence, cutover.epoch_id,
                   lag(cutover.epoch_id) OVER (ORDER BY cutover.cutover_id) AS previous_establishing_epoch
              FROM logging.log_event_provenance_cutover cutover
             WHERE cutover.cutover_kind IN ('INITIAL', 'REENTRY')
        )
        SELECT 1
          FROM logging.log_event_provenance_epoch epoch
          LEFT JOIN establishing ON establishing.epoch_id = epoch.epoch_id
          LEFT JOIN LATERAL (
              SELECT cutover.cutover_kind, cutover.boundary_sequence
                FROM logging.log_event_provenance_cutover cutover
               WHERE cutover.cutover_id < establishing.cutover_id
               ORDER BY cutover.cutover_id DESC
               LIMIT 1
          ) previous_cutover ON TRUE
         WHERE (SELECT count(*)
                  FROM logging.log_event_provenance_cutover cutover
                 WHERE cutover.epoch_id = epoch.epoch_id
                   AND cutover.cutover_kind IN ('INITIAL', 'REENTRY')) <> 1
            OR establishing.cutover_id IS NULL
            OR epoch.epoch_id <= COALESCE(establishing.previous_establishing_epoch, 0)
            OR epoch.last_storage_sequence > establishing.boundary_sequence
            OR (establishing.cutover_kind = 'INITIAL' AND epoch.first_storage_sequence <= 0)
            OR (establishing.cutover_kind = 'REENTRY'
                AND (previous_cutover.cutover_kind IS DISTINCT FROM 'ROLLBACK'
                     OR previous_cutover.boundary_sequence IS NULL
                     OR epoch.first_storage_sequence <= previous_cutover.boundary_sequence))
    ) THEN
        RAISE EXCEPTION 'restored epoch has ambiguous or insufficient establishing cutover evidence';
    END IF;

    SELECT cutover.cutover_kind, cutover.boundary_sequence
      INTO latest_kind, latest_boundary
      FROM logging.log_event_provenance_cutover cutover
     ORDER BY cutover.cutover_id DESC
     LIMIT 1;
    IF NOT FOUND OR latest_kind = 'ROLLBACK' THEN
        RAISE EXCEPTION 'restored provenance cutover is inactive';
    END IF;
    IF EXISTS (SELECT 1 FROM logging.log_event event
                WHERE event.storage_sequence > latest_boundary
                  AND (event.source_signature IS NULL OR octet_length(event.source_signature) <> 64
                       OR event.source_signature_format IS DISTINCT FROM 3
                       OR event.source_provenance IS DISTINCT FROM 'SIGNED'
                       OR event.correlation_id IS NOT NULL)) THEN
        RAISE EXCEPTION 'restored post-cutover row lacks current signed proof';
    END IF;

    CREATE TEMP TABLE log_event_restore_expected_current_proof (LIKE logging.log_event INCLUDING DEFAULTS)
        ON COMMIT DROP;
    ALTER TABLE pg_temp.log_event_restore_expected_current_proof
        ADD CONSTRAINT log_event_restore_expected_current_proof_check
        CHECK (source_signature IS NOT NULL
               AND octet_length(source_signature) = 64
               AND source_signature_format IS NOT DISTINCT FROM 3
               AND source_provenance IS NOT DISTINCT FROM 'SIGNED'
               AND correlation_id IS NULL) NOT VALID;
    SELECT pg_get_constraintdef(expected_constraint.oid)
      INTO expected_constraint_definition
      FROM pg_constraint expected_constraint
     WHERE expected_constraint.conrelid = 'pg_temp.log_event_restore_expected_current_proof'::regclass
       AND expected_constraint.conname = 'log_event_restore_expected_current_proof_check';
    SELECT pg_get_constraintdef(constraint_row.oid)
      INTO constraint_definition
      FROM pg_constraint constraint_row
     WHERE constraint_row.conrelid = 'logging.log_event'::regclass
       AND constraint_row.conname = 'log_event_post_cutover_source_proof';
    IF constraint_definition IS NULL
       OR regexp_replace(constraint_definition, ' NOT VALID$', '')
          IS DISTINCT FROM regexp_replace(expected_constraint_definition, ' NOT VALID$', '') THEN
        RAISE EXCEPTION 'restored post-cutover proof constraint is missing or incorrect';
    END IF;

    actual_ledger := encode(logging.log_event_provenance_ledger_digest(), 'hex');
    IF actual_ledger IS DISTINCT FROM lower(expected_ledger) THEN
        RAISE EXCEPTION 'restored provenance ledger does not match the retained baseline';
    END IF;
    PERFORM set_config('harmonia.restore_verification_succeeded', 'true', false);
END
$restore$;

SELECT COALESCE(current_setting('harmonia.restore_verification_succeeded', true), 'false') = 'true'
    AS restoration_succeeded \gset
\if :restoration_succeeded
SELECT true AS restoration_valid;
\else
\echo 'restoration verification did not complete'
DO $verification_incomplete$
BEGIN
    RAISE EXCEPTION 'restoration verification did not complete';
END
$verification_incomplete$;
\endif
