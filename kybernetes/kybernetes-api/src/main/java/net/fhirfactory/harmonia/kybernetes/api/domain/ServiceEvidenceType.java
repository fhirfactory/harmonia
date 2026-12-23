/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.domain;

/** Safe service evidence categories; no event payload or patient content is carried. */
public enum ServiceEvidenceType {
    /** Echo synchronous delivery has received the required acceptance acknowledgement. */
    ECHO_SYNC_ACK,
    /** Echo asynchronous admission has accepted the event; this does not itself prove later delivery. */
    ECHO_ASYNC_ADMISSION,
    /** The authoritative Logging persistence boundary confirmed commit. */
    ECHO_PERSISTENCE_COMMIT,
    /** Optional viewer observation, advisory and not an essential delivery path. */
    ECHO_VIEWER_ADVISORY,
    /** Kybernetes control-plane member evidence; no producer is established by this type alone. */
    KYBERNETES_MEMBER_HEARTBEAT,
    /** A mandatory capture operation's payload-free functional outcome; not an audit record. */
    AUDIT_CAPTURE_OUTCOME
}