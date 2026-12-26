/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.configuration;

/**
 * Mutable declaration of the organisation responsible for a solution and its designated contact.
 *
 * <p>The fields describe supplied ownership information only; they grant no permissions and do
 * not establish an authenticated identity. Contact details can be sensitive and must not be
 * included in diagnostics. An owner may populate or replace this value during configuration
 * assembly.</p>
 */
public class SolutionOwner {
    /** Supplied name of the organisation responsible for the solution. */
    private String organisationName;
    /** Supplied name of the organisation's designated contact. */
    private String contactName;
    /** Potentially sensitive supplied means of reaching the designated contact. */
    private String contactDetail;

    /** Creates an initially empty owner declaration for incremental population. */
    public SolutionOwner() {
    }

    /**
     * Returns the supplied organisation name, if present.
     *
     * @return the organisation name, or {@code null} before assignment
     */
    public String getOrganisationName() {
        return organisationName;
    }

    /**
     * Replaces the declared responsible organisation's name.
     *
     * @param organisationName supplied name; {@code null} clears the declaration
     */
    public void setOrganisationName(String organisationName) {
        this.organisationName = organisationName;
    }

    /**
     * Returns the designated contact's supplied name, if present.
     *
     * @return the contact name, or {@code null} before assignment
     */
    public String getContactName() {
        return contactName;
    }

    /**
     * Replaces the designated contact's supplied name.
     *
     * @param contactName supplied name; {@code null} clears the declaration
     */
    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    /**
     * Returns the supplied contact detail, which may contain sensitive information.
     *
     * @return the contact detail, or {@code null} before assignment
     */
    public String getContactDetail() {
        return contactDetail;
    }

    /**
     * Replaces the designated contact detail; callers remain responsible for protecting it.
     *
     * @param contactDetail sensitive supplied contact detail; {@code null} clears the declaration
     */
    public void setContactDetail(String contactDetail) {
        this.contactDetail = contactDetail;
    }
}