/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.central.passport;

import net.fhirfactory.harmonia.model.core.security.passport.Passport;
import net.fhirfactory.harmonia.themis.central.distribution.datatypes.AuthorityCurrencySnapshot;
import net.fhirfactory.harmonia.themis.core.passport.PassportCurrency;
/**
 * Durable Central boundary for Passport issuance, atomic replacement, revocation and authority currency. Mutations
 * share PostgreSQL epoch/sequence state so Satellite can detect changed or revoked credentials from a consistent
 * snapshot; the ledger does not authenticate external evidence or establish policy eligibility itself.
 */
public interface PassportLedger extends PassportCurrency {
    /**
     * Creates or validates the lifecycle schema and initial epoch row without issuing credentials.
     *
     * @throws PassportLedgerException if schema initialization fails
     */
    void initialize();

    /**
     * Reads the current identity/Role authority epoch used to invalidate previously issued Passports.
     *
     * @return current non-negative epoch
     * @throws PassportLedgerException if epoch authority cannot be read
     */
    long currentAuthorityEpoch();

    /**
     * Reads epoch, revocation sequence and bounded revoked-ID set from one consistent transaction snapshot.
     *
     * @return immutable currency state for a signed Central heartbeat
     * @throws PassportLedgerException if a complete view cannot be established
     */
    AuthorityCurrencySnapshot currentCurrencySnapshot();

    /**
     * Persists an issued Passport only while its authority epoch remains current; exact duplicate claims are idempotent.
     *
     * @param passport claims already authorized and signed by the lifecycle service
     * @throws PassportLedgerException if epoch changed or durable registration fails
     */
    void register(Passport passport);

    /**
     * Atomically inserts the replacement and revokes the still-current predecessor, advancing revocation sequence.
     *
     * @param current predecessor that must still match an active ledger row
     * @param replacement new Passport for the same identity and current authority epoch
     * @throws IllegalArgumentException if replacement identity or ID is invalid
     * @throws PassportLedgerException if predecessor/epoch is stale or the transaction fails
     */
    void replace(Passport current, Passport replacement);

    /**
     * Marks a Passport revoked and advances the revocation sequence only when it was not already revoked.
     *
     * @param passport Passport claims identifying the durable lifecycle record
     * @param reasonCode bounded non-sensitive reason identifier
     * @throws IllegalArgumentException if reasonCode is malformed
     * @throws PassportLedgerException if identity binding or durable update fails
     */
    void revoke(Passport passport, String reasonCode);
}