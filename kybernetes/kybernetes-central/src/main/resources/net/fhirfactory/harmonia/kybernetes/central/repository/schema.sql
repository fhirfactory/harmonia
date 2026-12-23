/*
 * Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */

-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
CREATE TABLE IF NOT EXISTS kybernetes_target_revision (
    revision BIGINT PRIMARY KEY CHECK (revision > 0),
    operation_id UUID NOT NULL UNIQUE,
    target_id VARCHAR(128) NOT NULL,
    xml_document BYTEA NOT NULL,
    payload_sha256 CHAR(64) NOT NULL,
    submitted_by VARCHAR(128) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    rollback_from_revision BIGINT NULL REFERENCES kybernetes_target_revision(revision)
);

CREATE TABLE IF NOT EXISTS kybernetes_target_operation (
    operation_id UUID PRIMARY KEY,
    payload_sha256 CHAR(64) NOT NULL,
    target_id VARCHAR(128) NOT NULL,
    expected_revision BIGINT NOT NULL CHECK (expected_revision >= 0),
    rollback_from_revision BIGINT NULL,
    submitted_by VARCHAR(128) NOT NULL,
    operation_status VARCHAR(16) NOT NULL CHECK (operation_status IN ('PENDING', 'ACTIVATED', 'REJECTED')),
    target_revision BIGINT NULL REFERENCES kybernetes_target_revision(revision),
    control_epoch BIGINT NULL,
    reason_code VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ NULL
);

CREATE TABLE IF NOT EXISTS kybernetes_effective_target (
    singleton BOOLEAN PRIMARY KEY DEFAULT TRUE CHECK (singleton),
    revision BIGINT NULL REFERENCES kybernetes_target_revision(revision),
    changed_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS kybernetes_control_state (
    singleton BOOLEAN PRIMARY KEY DEFAULT TRUE CHECK (singleton),
    state VARCHAR(24) NOT NULL CHECK (state IN ('NONE', 'HOLD_GLOBAL', 'SYSTEM_HALT')),
    control_epoch BIGINT NOT NULL CHECK (control_epoch >= 1),
    changed_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS kybernetes_control_operation (
    operation_id UUID PRIMARY KEY,
    expected_epoch BIGINT NOT NULL CHECK (expected_epoch >= 1),
    requested_state VARCHAR(24) NOT NULL CHECK (requested_state IN ('NONE', 'HOLD_GLOBAL', 'SYSTEM_HALT')),
    resulting_state VARCHAR(24) NOT NULL CHECK (resulting_state IN ('NONE', 'HOLD_GLOBAL', 'SYSTEM_HALT')),
    submitted_by VARCHAR(128) NOT NULL,
    evidence_type VARCHAR(32) NOT NULL,
    corroborating_agent_ids TEXT[] NOT NULL,
    operation_status VARCHAR(16) NOT NULL CHECK (operation_status IN ('APPLIED', 'REJECTED')),
    control_epoch BIGINT NOT NULL CHECK (control_epoch >= 1),
    reason_code VARCHAR(64) NOT NULL,
    completed_at TIMESTAMPTZ NOT NULL
);

-- Keep the exact Themis reason on each operation, including reassertions of an existing active cause.
-- Older rows retain NULL because the mutable current cause cannot prove historical request correspondence.
ALTER TABLE kybernetes_control_operation ADD COLUMN IF NOT EXISTS themis_reason VARCHAR(64);

-- DR-8.3 cause attribution: one row per authoritative restriction cause. A new cause always advances the control
-- epoch in the same transaction, so a recovery verified at an earlier epoch can never clear it. A verified clear
-- resolves exactly the causes recorded at or before the cleared epoch, in the same transaction as the clear.
CREATE TABLE IF NOT EXISTS kybernetes_control_cause (
    cause_id UUID PRIMARY KEY,
    control_epoch BIGINT NOT NULL CHECK (control_epoch >= 1),
    cause_source VARCHAR(16) NOT NULL CHECK (cause_source IN ('THEMIS', 'OPERATOR')),
    reason_code VARCHAR(64) NOT NULL,
    recorded_by VARCHAR(128) NOT NULL,
    asserted_at TIMESTAMPTZ NOT NULL,
    resolved_epoch BIGINT NULL CHECK (resolved_epoch IS NULL OR resolved_epoch > control_epoch)
);

CREATE INDEX IF NOT EXISTS kybernetes_control_cause_active
    ON kybernetes_control_cause (control_epoch) WHERE resolved_epoch IS NULL;


CREATE TABLE IF NOT EXISTS kybernetes_component_registration (
    solution_name VARCHAR(128) NOT NULL,
    component_concept VARCHAR(512) NOT NULL,
    instance_id UUID NOT NULL,
    incarnation BIGINT NOT NULL CHECK (incarnation > 0),
    component_id VARCHAR(128) NOT NULL,
    lifecycle VARCHAR(16) NOT NULL CHECK (lifecycle IN ('REGISTERED', 'DEREGISTERED')),
    registered_at TIMESTAMPTZ NOT NULL,
    heartbeat_at TIMESTAMPTZ NOT NULL,
    lease_until TIMESTAMPTZ NOT NULL,
    terminated_at TIMESTAMPTZ NULL,
    PRIMARY KEY (solution_name, component_concept, instance_id),
    UNIQUE (solution_name, component_concept, instance_id, incarnation)
);

CREATE TABLE IF NOT EXISTS kybernetes_component_observation (
    solution_name VARCHAR(128) NOT NULL,
    component_concept VARCHAR(512) NOT NULL,
    instance_id UUID NOT NULL,
    incarnation BIGINT NOT NULL CHECK (incarnation > 0),
    capabilities TEXT[] NOT NULL,
    availability VARCHAR(16) NOT NULL CHECK (availability IN ('AVAILABLE', 'UNAVAILABLE', 'UNKNOWN')),
    evidence_quality VARCHAR(16) NOT NULL CHECK (evidence_quality IN ('VERIFIED', 'QUALIFIED', 'UNVERIFIED')),
    observed_at TIMESTAMPTZ NOT NULL,
    valid_until TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (solution_name, component_concept, instance_id),
    FOREIGN KEY (solution_name, component_concept, instance_id, incarnation)
        REFERENCES kybernetes_component_registration
        (solution_name, component_concept, instance_id, incarnation) ON DELETE CASCADE,
    CHECK (valid_until > observed_at)
);

CREATE TABLE IF NOT EXISTS kybernetes_registration_history (
    operation_id UUID PRIMARY KEY,
    solution_name VARCHAR(128) NOT NULL,
    component_concept VARCHAR(512) NOT NULL,
    instance_id UUID NOT NULL,
    incarnation BIGINT NOT NULL CHECK (incarnation > 0),
    component_id VARCHAR(128) NOT NULL,
    event_type VARCHAR(16) NOT NULL CHECK (event_type IN ('REGISTERED', 'RECONFIRMED', 'DEREGISTERED')),
    occurred_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS kybernetes_current_state_epoch (
    singleton BOOLEAN PRIMARY KEY DEFAULT TRUE CHECK (singleton),
    state_epoch BIGINT NOT NULL CHECK (state_epoch >= 0)
);

CREATE TABLE IF NOT EXISTS kybernetes_writer_probe (
    probe_id UUID PRIMARY KEY,
    observer_id VARCHAR(128) NOT NULL,
    probed_at TIMESTAMPTZ NOT NULL
);


INSERT INTO kybernetes_effective_target (singleton, revision, changed_at)
VALUES (TRUE, NULL, CURRENT_TIMESTAMP)
ON CONFLICT (singleton) DO NOTHING;

INSERT INTO kybernetes_control_state (singleton, state, control_epoch, changed_at)
VALUES (TRUE, 'NONE', 1, CURRENT_TIMESTAMP)
ON CONFLICT (singleton) DO NOTHING;

INSERT INTO kybernetes_current_state_epoch (singleton, state_epoch)
VALUES (TRUE, 0)
ON CONFLICT (singleton) DO NOTHING;