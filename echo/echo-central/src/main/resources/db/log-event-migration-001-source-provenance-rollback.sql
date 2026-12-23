/*
 * Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */

-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
-- Controlled rollback stops post-cutover writers and records its sequence boundary; provenance evidence is preserved.
BEGIN;
LOCK TABLE logging.log_event IN ACCESS EXCLUSIVE MODE;

DO $rollback$
DECLARE
    active_kind TEXT;
    active_epoch BIGINT;
    boundary BIGINT;
BEGIN
    SELECT cutover_kind, epoch_id
      INTO active_kind, active_epoch
      FROM logging.log_event_provenance_cutover
     ORDER BY cutover_id DESC
     LIMIT 1;
    IF NOT FOUND OR active_kind = 'ROLLBACK' THEN
        RAISE EXCEPTION 'no active provenance cutover is available for rollback';
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint
                    WHERE conrelid = 'logging.log_event'::regclass
                      AND conname = 'log_event_post_cutover_source_proof') THEN
        RAISE EXCEPTION 'active provenance cutover is missing its post-cutover proof constraint';
    END IF;

    SELECT COALESCE(max(storage_sequence), 0)
      INTO boundary FROM logging.log_event;
    INSERT INTO logging.log_event_provenance_cutover (cutover_kind, boundary_sequence, epoch_id)
    VALUES ('ROLLBACK', boundary, active_epoch);
END
$rollback$;

ALTER TABLE logging.log_event
    DROP CONSTRAINT log_event_post_cutover_source_proof;
COMMIT;
