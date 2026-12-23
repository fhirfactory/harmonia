-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
-- Apply using the Kleio schema-owner account. Runtime connections are host supplied and are not an application API.
-- A Context binds exactly one local Value or a protected historical attestation.
-- Use a new synthetic schema. This installation does not migrate earlier evidence.
CREATE SCHEMA IF NOT EXISTS kleio;

-- CREATE TABLE IF NOT EXISTS does not compare an existing relation with the requested definition. Refuse the
-- superseded pre-release table and validate every pre-existing Increment 1 column before later DDL can reuse it.
DO $$
DECLARE
    expected_column RECORD;
    actual_type TEXT;
    actual_not_null BOOLEAN;
BEGIN
    IF to_regclass('kleio.audit_event') IS NOT NULL THEN
        RAISE EXCEPTION 'incompatible legacy Kleio audit_event table; explicit schema migration is required';
    END IF;

    FOR expected_column IN
        SELECT * FROM (VALUES
            ('audit_context', 'event_id', 'uuid', TRUE),
            ('audit_context', 'creation_xid', 'xid8', TRUE),
            ('audit_context', 'value_id', 'uuid', FALSE),
            ('audit_context', 'history_binding', 'text[]', FALSE),
            ('audit_context', 'enforcement_refs', 'text[]', FALSE),
            ('audit_context', 'operation_facts', 'text[]', FALSE),
            ('audit_context', 'corrects', 'uuid', FALSE),
            ('audit_context', 'captured_epoch_second', 'bigint', TRUE),
            ('audit_context', 'captured_nano', 'integer', TRUE),
            ('audit_context', 'persisted_epoch_second', 'bigint', TRUE),
            ('audit_context', 'persisted_nano', 'integer', TRUE),
            ('audit_context', 'origin_solution', 'text', TRUE),
            ('audit_context', 'origin_topic', 'text', TRUE),
            ('audit_context', 'origin_instance', 'uuid', TRUE),
            ('audit_context', 'detector_solution', 'text', TRUE),
            ('audit_context', 'detector_topic', 'text', TRUE),
            ('audit_context', 'detector_instance', 'uuid', TRUE),
            ('audit_context', 'classification_topic', 'text', FALSE),
            ('audit_context', 'container_concept', 'text', TRUE),
            ('audit_context', 'container_schema', 'text', TRUE),
            ('audit_context', 'container_media_type', 'text', TRUE),
            ('audit_context', 'content_concept', 'text', TRUE),
            ('audit_context', 'content_schema', 'text', TRUE),
            ('audit_context', 'content_media_type', 'text', TRUE),
            ('audit_context', 'detail_size', 'bigint', FALSE),
            ('audit_context', 'detail_language', 'text', FALSE),
            ('audit_context', 'detail_height', 'bigint', FALSE),
            ('audit_context', 'detail_width', 'bigint', FALSE),
            ('audit_context', 'detail_frames', 'bigint', FALSE),
            ('audit_context', 'detail_duration', 'text', FALSE),
            ('audit_context', 'detail_pages', 'bigint', FALSE),
            ('audit_context', 'detail_checksum', 'text', FALSE),
            ('audit_context', 'detail_checksum_algorithm', 'text', FALSE),
            ('audit_context', 'audit_checksum', 'text', TRUE),
            ('audit_context', 'context_sha256', 'bytea', TRUE),
            ('audit_value', 'value_id', 'uuid', TRUE),
            ('audit_value', 'event_id', 'uuid', TRUE),
            ('audit_value', 'content_bytes', 'bytea', TRUE),
            ('audit_value', 'content_sha256', 'bytea', TRUE),
            ('audit_context_route', 'event_id', 'uuid', TRUE),
            ('audit_context_route', 'sequence_number', 'integer', TRUE),
            ('audit_context_route', 'component_solution', 'text', TRUE),
            ('audit_context_route', 'component_topic', 'text', TRUE),
            ('audit_context_route', 'component_instance', 'uuid', TRUE),
            ('audit_context_security', 'event_id', 'uuid', TRUE),
            ('audit_context_security', 'requirement_number', 'integer', TRUE),
            ('audit_context_security', 'requirement_topic', 'text', TRUE),
            ('audit_context_source_label', 'event_id', 'uuid', TRUE),
            ('audit_context_source_label', 'label_number', 'integer', TRUE),
            ('audit_context_source_label', 'coding_json', 'json', TRUE)
        ) AS columns(table_name, column_name, data_type, not_null)
    LOOP
        IF to_regclass(format('kleio.%I', expected_column.table_name)) IS NOT NULL THEN
            SELECT format_type(attribute.atttypid, attribute.atttypmod), attribute.attnotnull
              INTO actual_type, actual_not_null
              FROM pg_attribute attribute
              JOIN pg_class relation ON relation.oid = attribute.attrelid
              JOIN pg_namespace schema ON schema.oid = relation.relnamespace
             WHERE schema.nspname = 'kleio'
               AND relation.relname = expected_column.table_name
               AND relation.relkind = 'r'
               AND attribute.attname = expected_column.column_name
               AND attribute.attnum > 0
               AND NOT attribute.attisdropped;
            IF NOT FOUND OR actual_type <> expected_column.data_type
                    OR actual_not_null <> expected_column.not_null THEN
                RAISE EXCEPTION 'incompatible existing Kleio audit schema column: %.%',
                    expected_column.table_name, expected_column.column_name;
            END IF;
        END IF;
    END LOOP;
END;
$$;

CREATE TABLE IF NOT EXISTS kleio.audit_context (
    event_id UUID PRIMARY KEY,
    -- Epoch-qualified top-level transaction identity survives xid wrap and SAVEPOINT release.
    creation_xid XID8 NOT NULL DEFAULT pg_current_xact_id(),
    value_id UUID UNIQUE,
    history_binding TEXT[],
    enforcement_refs TEXT[] CHECK (cardinality(enforcement_refs) = 3),
    operation_facts TEXT[] CHECK (cardinality(operation_facts) = 9),
    corrects UUID REFERENCES kleio.audit_context(event_id) ON DELETE RESTRICT CHECK (corrects <> event_id),
    CONSTRAINT audit_context_evidence CHECK (
        (value_id IS NOT NULL AND history_binding IS NULL) OR
        (value_id IS NULL AND history_binding IS NOT NULL AND cardinality(history_binding) = 11)
    ),
    -- One canonical representation per instant; seconds/nanoseconds preserve all Java Instant precision.
    captured_epoch_second BIGINT NOT NULL,
    captured_nano INTEGER NOT NULL CHECK (captured_nano BETWEEN 0 AND 999999999),
    persisted_epoch_second BIGINT NOT NULL,
    persisted_nano INTEGER NOT NULL CHECK (persisted_nano BETWEEN 0 AND 999999999),
    origin_solution TEXT NOT NULL,
    origin_topic TEXT NOT NULL,
    origin_instance UUID NOT NULL,
    detector_solution TEXT NOT NULL,
    detector_topic TEXT NOT NULL,
    detector_instance UUID NOT NULL,
    classification_topic TEXT,
    container_concept TEXT NOT NULL,
    container_schema TEXT NOT NULL,
    container_media_type TEXT NOT NULL,
    content_concept TEXT NOT NULL,
    content_schema TEXT NOT NULL,
    content_media_type TEXT NOT NULL,
    detail_size BIGINT,
    detail_language TEXT,
    detail_height BIGINT,
    detail_width BIGINT,
    detail_frames BIGINT,
    detail_duration TEXT,
    detail_pages BIGINT,
    detail_checksum TEXT,
    detail_checksum_algorithm TEXT,
    audit_checksum TEXT NOT NULL,
    context_sha256 BYTEA NOT NULL CHECK (octet_length(context_sha256) = 32),
    UNIQUE (event_id, value_id)
);

CREATE TABLE IF NOT EXISTS kleio.audit_value (
    value_id UUID PRIMARY KEY,
    event_id UUID NOT NULL UNIQUE,
    content_bytes BYTEA NOT NULL,
    content_sha256 BYTEA NOT NULL CHECK (octet_length(content_sha256) = 32),
    UNIQUE (value_id, event_id),
    CONSTRAINT audit_value_context_fk FOREIGN KEY (event_id, value_id)
        REFERENCES kleio.audit_context (event_id, value_id) DEFERRABLE INITIALLY DEFERRED
);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'audit_context_value_fk'
                   AND conrelid = 'kleio.audit_context'::regclass) THEN
        ALTER TABLE kleio.audit_context ADD CONSTRAINT audit_context_value_fk
            FOREIGN KEY (value_id, event_id) REFERENCES kleio.audit_value (value_id, event_id)
            DEFERRABLE INITIALLY DEFERRED;
    END IF;
END;
$$;

CREATE TABLE IF NOT EXISTS kleio.audit_context_route (
    event_id UUID NOT NULL REFERENCES kleio.audit_context (event_id) ON DELETE RESTRICT,
    -- INTEGER matches Calliope's Map<Integer, component> route key; no extra SMALLINT hop ceiling is imposed.
    sequence_number INTEGER NOT NULL CHECK (sequence_number >= 0),
    component_solution TEXT NOT NULL,
    component_topic TEXT NOT NULL,
    component_instance UUID NOT NULL,
    PRIMARY KEY (event_id, sequence_number)
);

CREATE TABLE IF NOT EXISTS kleio.audit_context_security (
    event_id UUID NOT NULL REFERENCES kleio.audit_context (event_id) ON DELETE RESTRICT,
    -- Integer ordinals match Java collection indexes and preserve the complete requirement set without narrowing.
    requirement_number INTEGER NOT NULL CHECK (requirement_number >= 0),
    requirement_topic TEXT NOT NULL,
    PRIMARY KEY (event_id, requirement_number),
    UNIQUE (event_id, requirement_topic)
);

CREATE TABLE IF NOT EXISTS kleio.audit_context_source_label (
    event_id UUID NOT NULL REFERENCES kleio.audit_context (event_id) ON DELETE RESTRICT,
    -- Integer ordinals preserve source Coding order using the native Java list index range.
    label_number INTEGER NOT NULL CHECK (label_number >= 0),
    coding_json JSON NOT NULL,
    PRIMARY KEY (event_id, label_number)
);

-- JSON (rather than TEXT or JSONB) validates syntax while preserving the exact FHIR Coding wrapper bytes,
-- including extension content and stable fingerprint input; native source labels remain separate from Topics.
COMMENT ON COLUMN kleio.audit_context_source_label.coding_json IS
    'HAPI-encoded FHIR R5 Parameters wrapper containing one source-native Coding; JSON validates syntax and preserves text/extensions.';

CREATE INDEX IF NOT EXISTS audit_context_captured_exact_idx
    ON kleio.audit_context (captured_epoch_second, captured_nano);
CREATE INDEX IF NOT EXISTS audit_context_origin_idx
    ON kleio.audit_context (origin_solution, origin_topic, origin_instance);
CREATE INDEX IF NOT EXISTS audit_context_classification_idx ON kleio.audit_context (classification_topic);
CREATE INDEX IF NOT EXISTS audit_context_route_component_idx
    ON kleio.audit_context_route (component_solution, component_topic, component_instance, event_id);
CREATE INDEX IF NOT EXISTS audit_context_security_topic_idx
    ON kleio.audit_context_security (requirement_topic, event_id);

CREATE OR REPLACE FUNCTION kleio.reject_audit_mutation()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    RAISE EXCEPTION 'Kleio audit Context and Value records are immutable' USING ERRCODE = '55000';
END;
$$;

-- Never trust an explicit caller-supplied creation transaction.
CREATE OR REPLACE FUNCTION kleio.stamp_context_transaction() RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    NEW.creation_xid := pg_current_xact_id();
    RETURN NEW;
END;
$$;
CREATE OR REPLACE TRIGGER stamp_context_transaction BEFORE INSERT ON kleio.audit_context
    FOR EACH ROW EXECUTE FUNCTION kleio.stamp_context_transaction();

-- A child may join its immutable parent only in the transaction that creates that parent. This prevents a later
-- transaction from filling in or changing route, security membership, or source evidence after establishment.
CREATE OR REPLACE FUNCTION kleio.require_initial_context_transaction()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM kleio.audit_context context_row
        WHERE context_row.event_id = NEW.event_id
          AND context_row.creation_xid = pg_current_xact_id()
    ) THEN
        RAISE EXCEPTION 'Kleio Context children must be inserted with their initial Context transaction'
            USING ERRCODE = '55000';
    END IF;
    RETURN NEW;
END;
$$;

DO $$
DECLARE
    target_table TEXT;
BEGIN
    FOREACH target_table IN ARRAY ARRAY[
        'audit_context', 'audit_value', 'audit_context_route',
        'audit_context_security', 'audit_context_source_label'
    ] LOOP
        IF NOT EXISTS (SELECT 1 FROM pg_trigger
                       WHERE tgname = target_table || '_no_update_or_delete'
                         AND tgrelid = format('kleio.%I', target_table)::regclass) THEN
            EXECUTE format('CREATE TRIGGER %I BEFORE UPDATE OR DELETE ON kleio.%I '
                           'FOR EACH ROW EXECUTE FUNCTION kleio.reject_audit_mutation()',
                           target_table || '_no_update_or_delete', target_table);
        END IF;
        IF NOT EXISTS (SELECT 1 FROM pg_trigger
                       WHERE tgname = target_table || '_no_truncate'
                         AND tgrelid = format('kleio.%I', target_table)::regclass) THEN
            EXECUTE format('CREATE TRIGGER %I BEFORE TRUNCATE ON kleio.%I '
                           'FOR EACH STATEMENT EXECUTE FUNCTION kleio.reject_audit_mutation()',
                           target_table || '_no_truncate', target_table);
        END IF;
    END LOOP;
END;
$$;

DO $$
DECLARE
    target_table TEXT;
BEGIN
    FOREACH target_table IN ARRAY ARRAY[
        'audit_context_route', 'audit_context_security', 'audit_context_source_label'
    ] LOOP
        IF NOT EXISTS (SELECT 1 FROM pg_trigger
                       WHERE tgname = target_table || '_initial_context_transaction'
                         AND tgrelid = format('kleio.%I', target_table)::regclass) THEN
            EXECUTE format('CREATE TRIGGER %I BEFORE INSERT ON kleio.%I '
                           'FOR EACH ROW EXECUTE FUNCTION kleio.require_initial_context_transaction()',
                           target_table || '_initial_context_transaction', target_table);
        END IF;
    END LOOP;
END;
$$;

-- IF NOT EXISTS also preserves a wrong same-named constraint, index, or trigger. Verify the actual installed
-- relational rules before the schema is usable; do not silently treat a partial pre-release schema as compatible.
DO $$
DECLARE
    expected_constraint RECORD;
    expected_check RECORD;
    expected_restrict RECORD;
    expected_index RECORD;
    expected_trigger RECORD;
    actual_check_definition TEXT;
    actual_foreign_key_definition TEXT;
BEGIN
    FOR expected_constraint IN
        SELECT * FROM (VALUES
            ('audit_context', 'audit_context_pkey', 'p', 'PRIMARY KEY (event_id)'),
            ('audit_context', 'audit_context_value_id_key', 'u', 'UNIQUE (value_id)'),
            ('audit_context', 'audit_context_event_id_value_id_key', 'u', 'UNIQUE (event_id, value_id)'),
            ('audit_context', 'audit_context_corrects_fkey', 'f', 'FOREIGN KEY (corrects)'),
            ('audit_context', 'audit_context_value_fk', 'f', 'FOREIGN KEY (value_id, event_id)'),
            ('audit_value', 'audit_value_pkey', 'p', 'PRIMARY KEY (value_id)'),
            ('audit_value', 'audit_value_event_id_key', 'u', 'UNIQUE (event_id)'),
            ('audit_value', 'audit_value_value_id_event_id_key', 'u', 'UNIQUE (value_id, event_id)'),
            ('audit_value', 'audit_value_context_fk', 'f', 'FOREIGN KEY (event_id, value_id)'),
            ('audit_context_route', 'audit_context_route_pkey', 'p', 'PRIMARY KEY (event_id, sequence_number)'),
            ('audit_context_route', 'audit_context_route_event_id_fkey', 'f', 'FOREIGN KEY (event_id)'),
            ('audit_context_security', 'audit_context_security_pkey', 'p',
                'PRIMARY KEY (event_id, requirement_number)'),
            ('audit_context_security', 'audit_context_security_event_id_requirement_topic_key', 'u',
                'UNIQUE (event_id, requirement_topic)'),
            ('audit_context_security', 'audit_context_security_event_id_fkey', 'f', 'FOREIGN KEY (event_id)'),
            ('audit_context_source_label', 'audit_context_source_label_pkey', 'p',
                'PRIMARY KEY (event_id, label_number)'),
            ('audit_context_source_label', 'audit_context_source_label_event_id_fkey', 'f', 'FOREIGN KEY (event_id)')
        ) AS expected_constraints(table_name, constraint_name, constraint_type, definition_prefix)
    LOOP
        IF NOT EXISTS (
            SELECT 1 FROM pg_constraint constraint_row
            WHERE constraint_row.conrelid = format('kleio.%I', expected_constraint.table_name)::regclass
              AND constraint_row.conname = expected_constraint.constraint_name
              AND constraint_row.contype::TEXT = expected_constraint.constraint_type
              AND constraint_row.convalidated
              AND (constraint_row.contype <> 'f' OR (
                  constraint_row.confrelid = CASE WHEN constraint_row.conname = 'audit_context_value_fk'
                      THEN 'kleio.audit_value'::regclass ELSE 'kleio.audit_context'::regclass END
                  AND constraint_row.confupdtype = 'a'
                  AND ARRAY(SELECT attname::text FROM unnest(constraint_row.confkey)
                      WITH ORDINALITY AS keys(num, pos)
                      JOIN pg_attribute ON attrelid = constraint_row.confrelid AND attnum = keys.num
                      ORDER BY keys.pos) = CASE WHEN constraint_row.conname = 'audit_context_value_fk'
                          THEN ARRAY['value_id','event_id']
                          WHEN constraint_row.conname = 'audit_value_context_fk' THEN ARRAY['event_id','value_id']
                          ELSE ARRAY['event_id'] END))
              AND left(pg_get_constraintdef(constraint_row.oid),
                       length(expected_constraint.definition_prefix)) = expected_constraint.definition_prefix
        ) THEN
            RAISE EXCEPTION 'incompatible Kleio audit constraint: %.%',
                expected_constraint.table_name, expected_constraint.constraint_name;
        END IF;
    END LOOP;

    FOR expected_check IN
        SELECT * FROM (VALUES
            ('audit_context', 'audit_context_evidence',
                'checkvalue_idisnotnullandhistory_bindingisnullorvalue_idisnullandhistory_bindingisnotnullandcardinalityhistory_binding=11'),
            ('audit_context', 'audit_context_captured_nano_check',
                'checkcaptured_nano>=0andcaptured_nano<=999999999'),
            ('audit_context', 'audit_context_persisted_nano_check',
                'checkpersisted_nano>=0andpersisted_nano<=999999999'),
            ('audit_context', 'audit_context_context_sha256_check', 'checkoctet_lengthcontext_sha256=32'),
            ('audit_value', 'audit_value_content_sha256_check', 'checkoctet_lengthcontent_sha256=32'),
            ('audit_context_route', 'audit_context_route_sequence_number_check', 'checksequence_number>=0'),
            ('audit_context_security', 'audit_context_security_requirement_number_check', 'checkrequirement_number>=0'),
            ('audit_context_source_label', 'audit_context_source_label_label_number_check', 'checklabel_number>=0')
        ) AS expected_checks(table_name, constraint_name, normalized_definition)
    LOOP
        SELECT lower(regexp_replace(pg_get_constraintdef(constraint_row.oid), '[[:space:]()]', '', 'g'))
          INTO actual_check_definition
          FROM pg_constraint constraint_row
         WHERE constraint_row.conrelid = format('kleio.%I', expected_check.table_name)::regclass
           AND constraint_row.conname = expected_check.constraint_name
           AND constraint_row.contype = 'c' AND constraint_row.convalidated;
        IF NOT FOUND OR actual_check_definition <> expected_check.normalized_definition THEN
            RAISE EXCEPTION 'incompatible Kleio audit check constraint: %.%',
                expected_check.table_name, expected_check.constraint_name;
        END IF;
    END LOOP;

    FOR expected_restrict IN
        SELECT * FROM (VALUES
            ('audit_context_route', 'audit_context_route_event_id_fkey'),
            ('audit_context_security', 'audit_context_security_event_id_fkey'),
            ('audit_context_source_label', 'audit_context_source_label_event_id_fkey')
        ) AS restrictive_foreign_keys(table_name, constraint_name)
    LOOP
        SELECT pg_get_constraintdef(constraint_row.oid)
          INTO actual_foreign_key_definition
          FROM pg_constraint constraint_row
         WHERE constraint_row.conrelid = format('kleio.%I', expected_restrict.table_name)::regclass
           AND constraint_row.conname = expected_restrict.constraint_name
           AND constraint_row.contype = 'f';
        IF NOT FOUND OR position('ON DELETE RESTRICT' IN actual_foreign_key_definition) = 0 THEN
            RAISE EXCEPTION 'Kleio audit child must not cascade from Context: %.%',
                expected_restrict.table_name, expected_restrict.constraint_name;
        END IF;
    END LOOP;

    IF EXISTS (SELECT 1 FROM pg_constraint
               WHERE conrelid = 'kleio.audit_context'::regclass
                 AND conname = 'audit_context_value_fk'
                 AND (NOT condeferrable OR NOT condeferred))
       OR EXISTS (SELECT 1 FROM pg_constraint
                  WHERE conrelid = 'kleio.audit_value'::regclass
                    AND conname = 'audit_value_context_fk'
                    AND (NOT condeferrable OR NOT condeferred)) THEN
        RAISE EXCEPTION 'Context and Value reciprocal bindings must be initially deferred';
    END IF;

    FOR expected_index IN
        SELECT * FROM (VALUES
            ('audit_context_captured_exact_idx', '(captured_epoch_second, captured_nano)'),
            ('audit_context_origin_idx', '(origin_solution, origin_topic, origin_instance)'),
            ('audit_context_classification_idx', '(classification_topic)'),
            ('audit_context_route_component_idx', '(component_solution, component_topic, component_instance, event_id)'),
            ('audit_context_security_topic_idx', '(requirement_topic, event_id)')
        ) AS expected_indexes(index_name, key_definition)
    LOOP
        IF NOT EXISTS (
            SELECT 1 FROM pg_class index_relation
            JOIN pg_namespace index_schema ON index_schema.oid = index_relation.relnamespace
            JOIN pg_index index_metadata ON index_metadata.indexrelid = index_relation.oid
            WHERE index_schema.nspname = 'kleio'
              AND index_relation.relname = expected_index.index_name
              AND index_metadata.indpred IS NULL
              AND index_metadata.indexprs IS NULL
              AND index_metadata.indrelid = CASE expected_index.index_name
                  WHEN 'audit_context_route_component_idx' THEN 'kleio.audit_context_route'::regclass
                  WHEN 'audit_context_security_topic_idx' THEN 'kleio.audit_context_security'::regclass
                  ELSE 'kleio.audit_context'::regclass END
              AND index_metadata.indisvalid
              AND index_metadata.indisready
              AND position(expected_index.key_definition IN pg_get_indexdef(index_relation.oid)) > 0
        ) THEN
            RAISE EXCEPTION 'incompatible or invalid Kleio audit index: %', expected_index.index_name;
        END IF;
    END LOOP;

    FOR expected_trigger IN
        SELECT * FROM (VALUES
            ('audit_context', 'audit_context_no_update_or_delete', 'reject_audit_mutation', 'BEFORE DELETE OR UPDATE'),
            ('audit_context', 'audit_context_no_truncate', 'reject_audit_mutation', 'BEFORE TRUNCATE'),
            ('audit_value', 'audit_value_no_update_or_delete', 'reject_audit_mutation', 'BEFORE DELETE OR UPDATE'),
            ('audit_value', 'audit_value_no_truncate', 'reject_audit_mutation', 'BEFORE TRUNCATE'),
            ('audit_context_route', 'audit_context_route_no_update_or_delete', 'reject_audit_mutation',
                'BEFORE DELETE OR UPDATE'),
            ('audit_context_route', 'audit_context_route_no_truncate', 'reject_audit_mutation', 'BEFORE TRUNCATE'),
            ('audit_context_security', 'audit_context_security_no_update_or_delete', 'reject_audit_mutation',
                'BEFORE DELETE OR UPDATE'),
            ('audit_context_security', 'audit_context_security_no_truncate', 'reject_audit_mutation', 'BEFORE TRUNCATE'),
            ('audit_context_source_label', 'audit_context_source_label_no_update_or_delete', 'reject_audit_mutation',
                'BEFORE DELETE OR UPDATE'),
            ('audit_context_source_label', 'audit_context_source_label_no_truncate', 'reject_audit_mutation',
                'BEFORE TRUNCATE'),
            ('audit_context_route', 'audit_context_route_initial_context_transaction',
                'require_initial_context_transaction', 'BEFORE INSERT'),
            ('audit_context_security', 'audit_context_security_initial_context_transaction',
                'require_initial_context_transaction', 'BEFORE INSERT'),
            ('audit_context_source_label', 'audit_context_source_label_initial_context_transaction',
                'require_initial_context_transaction', 'BEFORE INSERT')
        ) AS expected_triggers(table_name, trigger_name, function_name, timing)
    LOOP
        IF NOT EXISTS (
            SELECT 1 FROM pg_trigger trigger_row
            JOIN pg_proc trigger_function ON trigger_function.oid = trigger_row.tgfoid
            WHERE trigger_row.tgrelid = format('kleio.%I', expected_trigger.table_name)::regclass
              AND trigger_row.tgname = expected_trigger.trigger_name
              AND trigger_row.tgenabled = 'O'
              AND trigger_function.pronamespace = 'kleio'::regnamespace
              AND trigger_function.proname = expected_trigger.function_name
              AND position(expected_trigger.timing IN pg_get_triggerdef(trigger_row.oid)) > 0
        ) THEN
            RAISE EXCEPTION 'incompatible or disabled Kleio audit trigger: %.%; observed %',
                expected_trigger.table_name, expected_trigger.trigger_name,
                COALESCE((SELECT pg_get_triggerdef(trigger_row.oid) || ' enabled=' || trigger_row.tgenabled::TEXT
                          || ' function=' || trigger_function.proname
                          FROM pg_trigger trigger_row
                          JOIN pg_proc trigger_function ON trigger_function.oid = trigger_row.tgfoid
                          WHERE trigger_row.tgrelid = format('kleio.%I', expected_trigger.table_name)::regclass
                            AND trigger_row.tgname = expected_trigger.trigger_name), 'missing');
        END IF;
    END LOOP;

    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = 'kleio' AND table_name = 'audit_context'
                 AND column_name IN ('content_bytes', 'payload_bytes', 'assertion_json',
                                     'fhir_audit_event_json', 'supporting_evidence_json',
                                     'captured_at', 'persisted_at', 'payload_detail_index')) THEN
        RAISE EXCEPTION 'Context contains a duplicate payload, timestamp, or unauthorized detail-position column';
    END IF;
END;
$$;

/*
 * Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */

-- Separate access evidence. The reader has no write access to the event tables.
CREATE TABLE IF NOT EXISTS kleio.audit_access (
    access_id UUID PRIMARY KEY,
    event_id UUID NOT NULL REFERENCES kleio.audit_context(event_id),
    reader_id UUID NOT NULL,
    access_kind TEXT NOT NULL CHECK (access_kind IN ('NATIVE_READ','SUMMARY_DISCLOSURE')),
    accessed_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp()
);
CREATE OR REPLACE TRIGGER audit_access_immutable
    BEFORE UPDATE OR DELETE OR TRUNCATE ON kleio.audit_access
    FOR EACH STATEMENT EXECUTE FUNCTION kleio.reject_audit_mutation();
