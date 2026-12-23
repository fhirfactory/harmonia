/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.api.security;

/** Kybernetes business operations evaluated by existing Themis policy. */
public enum KybernetesOperation {
    /** Read the effective target through a governed management interface. */
    TARGET_READ,
    /** Submit or activate an administrator-controlled target change. */
    TARGET_ACTIVATE,
    /** Create a new revision from previously accepted target content. */
    TARGET_ROLLBACK,
    /** Register a live participant incarnation. */
    AGENT_REGISTER,
    /** Remove a live participant registration. */
    AGENT_DEREGISTER,
    /** Renew a participant's bounded lease. */
    AGENT_HEARTBEAT,
    /** Submit a participant's scoped operational observation. */
    AGENT_OBSERVATION,
    /** Read participant state through the scoped Agent management view. */
    AGENT_STATE_READ,
    /** Retained inert catalogue context; no production route invokes it under DR-3. */
    SYSTEM_HALT_REPORT,
    /** Forward a verified integrity observation without granting operational control. */
    THEMIS_INTEGRITY_REPORT,
    /** Request a deployment-wide operational hold. */
    GLOBAL_HOLD,
    /** Request evidence-based reassessment of an active restriction. */
    GLOBAL_RECOVERY,
    /** Read governed aggregate operational state. */
    SYSTEM_STATE_READ,
    /** Read scoped operational metrics. */
    METRICS_READ
}