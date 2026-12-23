/*
 * Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
CREATE TABLE primitive (id uuid PRIMARY KEY, body bytea NOT NULL);
CREATE TABLE documents (id uuid PRIMARY KEY, body bytea NOT NULL);
CREATE TABLE heads (id uuid PRIMARY KEY, version bigint NOT NULL, body bytea NOT NULL);
CREATE TABLE history (id uuid NOT NULL, version bigint NOT NULL, body bytea NOT NULL,
                      PRIMARY KEY (id, version));
