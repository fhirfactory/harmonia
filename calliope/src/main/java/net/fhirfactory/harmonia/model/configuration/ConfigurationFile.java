/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

/**
 * Mutable declaration of supplied configuration-file metadata.
 *
 * <p>This value is populated by its owner during configuration assembly and is not an effective
 * configuration snapshot. Setting its file name performs no file access; the version is a
 * declaration revision, and the checksum is opaque supplied text that establishes neither
 * integrity nor authority.</p>
 */
public class ConfigurationFile {
    /** Supplied file name only; assignment performs no filesystem operation. */
    private String configurationFileName;
    /** Supplied revision of this declaration, independent of software and Topic versions. */
    private String version;
    /** Opaque supplied content-integrity text; no validation or authenticity is implied. */
    private String checksum;

    /** Creates an initially empty declaration for incremental population. */
    public ConfigurationFile() {
    }

    /**
     * Returns the supplied file name, if one has been declared.
     *
     * @return the current file-name value, or {@code null} before assignment
     */
    public String getConfigurationFileName() {
        return configurationFileName;
    }

    /**
     * Replaces the declared file name without opening, resolving, or validating a file.
     *
     * @param configurationFileName supplied file-name text; {@code null} clears the declaration
     */
    public void setConfigurationFileName(String configurationFileName) {
        this.configurationFileName = configurationFileName;
    }

    /**
     * Returns the declaration's own revision, independent of software and Topic versions.
     *
     * @return the supplied declaration revision, or {@code null} before assignment
     */
    public String getVersion() {
        return version;
    }

    /**
     * Replaces the declaration revision without interpreting it as a software release.
     *
     * @param version supplied declaration-revision text; {@code null} clears the declaration
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * Returns the supplied opaque checksum text without verifying it.
     *
     * @return the checksum text, or {@code null} before assignment
     */
    public String getChecksum() {
        return checksum;
    }

    /**
     * Replaces the checksum text without calculating, canonicalising, or authenticating it.
     *
     * @param checksum opaque supplied text; {@code null} clears the declaration
     */
    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }
}