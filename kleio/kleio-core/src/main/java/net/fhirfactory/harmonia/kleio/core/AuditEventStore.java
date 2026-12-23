/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Kleio-owned persistence boundary for immutable audit capture assertions.
 *
 * <p>This contract is format- and database-neutral. Retrieval is an internal Kleio persistence operation, not an
 * application-facing disclosure service. Implementations must not report a positive result before commit is
 * authoritatively confirmed; an uncertain commit remains explicitly unconfirmed and is reconciled by stable UUID.</p>
 */
public interface AuditEventStore {
    /**
     * Establishes an assertion or reconciles it against an existing event with the same stable identity.
     *
     * @param assertion immutable source assertion
     * @param detector authenticated software instance that actually detected capture, independently verified even when also origin or writer
     * @return committed, unconfirmed, or definitive-failure result; only committed results contain a persisted parcel
     * @throws NullPointerException when the source assertion or detector is absent
     */
    AuditPersistenceResult establish(AuditParcel assertion, SoftwareComponentInstanceReference detector);

    /**
     * Retrieves the exact committed assertion and its persistence facts by stable identity.
     *
     * @param identifier parcel UUID
     * @return the committed parcel, or empty when no authoritative row exists
     * @throws AuditStoreException when retrieval fails or a stored event/evidence association is corrupt; failure
     *         is never represented as absence
     */
    Optional<AuditParcel> retrieve(UUID identifier);

    /**
     * Selects Context fields only; implementations must not read or return Value bytes for this operation.
     *
     * @param query exact metadata filters and required positive result limit
     * @return immutable matching metadata, excluding every captured Value byte
     */
    List<AuditContextMetadata> selectMetadata(AuditContextQuery query);
}