/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import net.fhirfactory.harmonia.kleio.core.transport.JGroupsAuditExchange.VerifiedReceipt;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;

/**
 * Immutable outcome of one audit persistence attempt.
 *
 * <p>{@link Status#COMMITTED} is the only positive result and requires either local storage evidence or a verified remote receipt.
 * {@link Status#UNCONFIRMED} means no success may be credited because commit or required evidence is unresolved.
 * {@link Status#DEFINITIVE_FAILURE} identifies a known rejection, including a conflicting assertion.</p>
 *
 * @param identifier stable capture UUID used for retry and reconciliation
 * @param status semantic result category; only {@code COMMITTED} is positive
 * @param persistedParcel committed immutable parcel, present only for a valid committed result
 * @param receipt a verified remote outcome without disclosure of the stored event
 * @param failureCode bounded non-sensitive reason, present only for a non-committed result
 */
public record AuditPersistenceResult(UUID identifier, Status status, Optional<AuditParcel> persistedParcel,
                                     Optional<FailureCode> failureCode, Optional<VerifiedReceipt> receipt) {
    /** Construct a local store result or a non-positive outcome. */
    public AuditPersistenceResult(UUID identifier, Status status, Optional<AuditParcel> persistedParcel,
                                  Optional<FailureCode> failureCode) {
        this(identifier, status, persistedParcel, failureCode, Optional.empty());
    }

    /** Consume a receipt only after authenticated exchange and current host checks. */
    public static AuditPersistenceResult confirmed(VerifiedReceipt receipt) {
        return new AuditPersistenceResult(receipt.identifier(), Status.COMMITTED, Optional.empty(),
                Optional.empty(), Optional.of(receipt));
    }

    /** Match the exact submitted assertion without reconstructing the stored event or its route. */
    public boolean confirms(AuditParcel source) {
        return status == Status.COMMITTED && (receipt.filter(r -> r.matches(source)).isPresent()
                || persistedParcel.filter(source::sameAssertion).isPresent());
    }

    /** Enforces the public result invariant independently of its convenience factories. */
    public AuditPersistenceResult {
        Objects.requireNonNull(identifier, "identifier");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(persistedParcel, "persistedParcel");
        Objects.requireNonNull(failureCode, "failureCode");
        Objects.requireNonNull(receipt);
        if (receipt.isPresent() && (!receipt.get().identifier().equals(identifier) || status != Status.COMMITTED)) {
            throw new IllegalArgumentException("Mismatched remote receipt");
        }
        if (status == Status.COMMITTED && (persistedParcel.isPresent() == receipt.isPresent() || failureCode.isPresent())) {
            throw new IllegalArgumentException("A committed result requires one source of establishment evidence");
        }
        if (persistedParcel.isPresent() && persistedParcel.orElseThrow().getTimePersisted().isEmpty()) {
            throw new IllegalArgumentException("A committed result requires an established parcel");
        }
        if (status != Status.COMMITTED && (persistedParcel.isPresent() || failureCode.isEmpty())) {
            throw new IllegalArgumentException("A non-committed result requires only a failure code");
        }
        if (persistedParcel.isPresent() && !identifier.equals(persistedParcel.orElseThrow().getIdentifier())) {
            throw new IllegalArgumentException("The persisted parcel identity must match the result identity");
        }
    }

    /** The mutually exclusive durable outcome categories exposed to callers. */
    public enum Status {
        /** The database confirmed commit and the parcel carries its authoritative persistence facts. */
        COMMITTED,
        /** Commit or required evidence is unresolved; callers must not report success or definitive failure. */
        UNCONFIRMED,
        /** Rejection was established and the persistence attempt is not credited. */
        DEFINITIVE_FAILURE
    }

    /** Bounded reason codes that never include payload or implementation diagnostics. */
    public enum FailureCode {
        /** Commit was attempted but its durable result could not be established. */
        COMMIT_OUTCOME_UNCERTAIN,
        /** Local dispatch or authenticated Central admission refused this attempt for lack of capacity. */
        DISPATCH_FULL,
        /** Local admission had already stopped. */
        DISPATCH_CLOSED,
        /** A source locator lacks independent proof of exact historical byte retrieval. */
        SOURCE_EVIDENCE_UNVERIFIED,
        /** A configured operational byte ceiling rejected the whole inline Value before any database write. */
        CONTENT_SIZE_LIMIT_EXCEEDED,
        /** Stable UUID already identifies a different complete assertion or detector. */
        CONFLICTING_ASSERTION,
        /** Required storage operation failed or returned an indeterminate database outcome. */
        STORAGE_FAILURE,
        /** Stored evidence failed integrity or native projection checks during reconciliation. */
        CORRUPT_RECORD,
        /** Input violates a model, reference, or supported serialization contract. */
        INVALID_ASSERTION
    }

    /**
     * Creates a positive result only for the exact parcel returned after authoritative commit.
     *
     * @param parcel immutable established parcel returned after commit
     * @return valid positive persistence result
     * @throws IllegalArgumentException when the parcel has no persistence time
     */
    public static AuditPersistenceResult committed(AuditParcel parcel) {
        AuditParcel value = Objects.requireNonNull(parcel, "parcel");
        if (value.getTimePersisted().isEmpty()) {
            throw new IllegalArgumentException("A committed parcel requires a persistence time");
        }
        return new AuditPersistenceResult(value.getIdentifier(), Status.COMMITTED, Optional.of(value), Optional.empty());
    }

    /**
     * Creates an unresolved result without exposing any uncommitted parcel.
     *
     * @param identifier stable event identity
     * @param reason bounded reason the result cannot be credited as success or definitive failure
     * @return valid unconfirmed outcome
     */
    public static AuditPersistenceResult unresolved(UUID identifier, FailureCode reason) {
        return new AuditPersistenceResult(identifier, Status.UNCONFIRMED, Optional.empty(),
                Optional.of(Objects.requireNonNull(reason, "reason")));
    }

    /**
     * Creates a definitive rejection without exposing any partial record.
     *
     * @param identifier stable event identity
     * @param reason bounded rejection reason
     * @return valid definitive-failure outcome
     */
    public static AuditPersistenceResult rejected(UUID identifier, FailureCode reason) {
        return new AuditPersistenceResult(identifier, Status.DEFINITIVE_FAILURE, Optional.empty(),
                Optional.of(Objects.requireNonNull(reason, "reason")));
    }
}