/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.distribution.valuesets;

/** Fixed Central policy operations for Satellite control; each value resolves to a governed vocabulary entry. */
public enum SatelliteControlOperation {
    REGISTER("satelliteRegister"),
    HEARTBEAT("satelliteHeartbeat"),
    POLL("satellitePoll"),
    RETRIEVE("satelliteSnapshotRetrieve");

    private final String vocabularyId;

    SatelliteControlOperation(String vocabularyId) {
        this.vocabularyId = vocabularyId;
    }

    /**
     * Returns the release-owned operation identifier used to construct the registered request.
     *
     * @return vocabulary definition key, never caller supplied text
     */
    public String vocabularyId() {
        return vocabularyId;
    }
}