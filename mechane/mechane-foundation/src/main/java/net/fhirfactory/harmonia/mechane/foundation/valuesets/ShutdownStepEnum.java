/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.valuesets;

/**
 * Ordered release obligations. Declaration order fixes execution within the seven
 * stages. Only these fixed identifiers may reach shutdown failure diagnostics.
 */
public enum ShutdownStepEnum {
    /** Application and contained general processing. */
    GENERAL_PROCESSES(1),
    /** Configured Petasos work and connections. */
    PETASOS(1),
    /** Kleio mandatory audit drain. */
    KLEIO(2),
    /** Shared engine and route resources. */
    CAMEL(3),
    /** Themis policy services. */
    THEMIS(4),
    /** Echo forwarding, leaving Local-Logger active. */
    ECHO(5),
    /** Final metrics drain while managed execution remains available. */
    METRICS(6),
    /** Last managed execution release. */
    MOIRAI(6),
    /** Mesh subscription release without managed executors. */
    SUBSCRIPTIONS(7),
    /** Mesh publication release without managed executors. */
    PUBLICATIONS(7),
    /** Last local transport release after all communications obligations. */
    MESH(7);

    private final int stage;

    ShutdownStepEnum(int stage) {
        this.stage = stage;
    }

    /** {@return mandatory relative shutdown stage, from 1 through 7} */
    public int stage() {
        return stage;
    }
}
