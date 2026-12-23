/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.security.MessageDigest;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import javax.sql.DataSource;
import net.fhirfactory.harmonia.kleio.core.transport.ProtectedAuditChannel;
import net.fhirfactory.harmonia.kleio.fhir.AuditEventMapper;
import net.fhirfactory.harmonia.kleio.core.AuditOperation;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement.Evidence;
import net.fhirfactory.harmonia.kleio.core.AuditEnforcement;
import net.fhirfactory.harmonia.kleio.core.AuditPersistenceResult;
import net.fhirfactory.harmonia.kleio.core.transport.JGroupsAuditExchange;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * Protected Central endpoint. The authenticated sending member is not necessarily
 * the origin, detector or actor. Resolve all three independently. Establishment
 * and release of a receipt are separate decisions on opposite sides of commit.
 */
public final class AuditCentral implements JGroupsAuditExchange.Provider {
    /** The production host must check current processing permission and local Themis authority on each call. */
    public interface Authority {
        /**
         * Verify producer, purpose, exact assertion, source revision and complete
         * markings against trusted facts. Throw on absence, denial or uncertainty.
         * Import additionally requires the protected original source attribution.
         */
        Admission admit(UUID member, AuditParcel source);

        /** Require independent custody, provenance, current import authority and historical binding. */
        default Admission admitJournal(UUID member, AuditParcel source) {
            throw new SecurityException("Journal import withheld");
        }

        /** No reservation without trusted facts distinguishing new mandatory work from recovery. */
        default CentralCapacity.Work workload(UUID member, Admission admission, AuditParcel source) {
            return CentralCapacity.Work.OPTIONAL;
        }

        /** Recheck this responder's permission to confirm this exact durable result to the member. */
        boolean confirm(UUID member, Admission admission, AuditParcel established);
    }

    /** Trusted assignment for this occurrence, never accepted from the wire. */
    public record Admission(SoftwareComponentInstanceReference detector, AuditOperation operation, Evidence evidence) {
        /** A normal submission may use its existing protected operation assignment. */
        public Admission(SoftwareComponentInstanceReference detector, AuditOperation operation) {
            this(detector, operation, null);
        }

        /** Resolve the dispatch record independently and re-evaluate current Central facts. */
        public static Admission verified(SoftwareComponentInstanceReference detector, AuditOperation operation,
                                         UUID verifiedDispatchRecord, AuditEnforcement.Facts central,
                                         boolean importing, java.time.Instant now) {
            var path = AuditEnforcement.check(central, importing, now);
            return new Admission(detector, operation, new Evidence(verifiedDispatchRecord, central.evidence(), path));
        }

        /** Both the detector and operation must be independently attributable before storage. */
        public Admission {
            Objects.requireNonNull(detector);
            Objects.requireNonNull(operation);
        }

        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Protected audit admission"; }
    }

    private final PostgreSqlAuditEventStore store;
    private final Authority authority;
    private final CentralCapacity capacity;

    /**
     * Start one provisioned writer on its own unopened receiving channel.
     * Derive every stage from the same validated profile and fixed target membership.
     * The host supplies independent membership fencing, current authority and historical
     * evidence. It must keep those sources and the database pool alive until the channel
     * closes and transactions drain. Failed startup releases the dedicated channel.
     */
    public static void start(ProtectedAuditChannel channel, String group, DataSource writer,
                             SoftwareComponentInstanceReference identity, KleioPersistenceStartupConfiguration config,
                             HistoricalEvidence history, GovernedCentralAuthority.Host facts,
                             int index, int members, BooleanSupplier owner) {
        Objects.requireNonNull(channel);
        try {
            var timing = channel.timing();
            var capacity = new CentralCapacity(timing, index, members, owner);
            var store = new PostgreSqlAuditEventStore(writer, identity, new AuditEventMapper(), config, history, timing);
            var endpoint = new AuditCentral(store, new GovernedCentralAuthority(facts), capacity);
            if (!owner.getAsBoolean()) throw new SecurityException("Central assignment unavailable");
            JGroupsAuditExchange.serve(channel, group, endpoint, capacity.members());
        } catch (RuntimeException failure) {
            channel.close();
            throw failure;
        }
    }

    /** Bind a writer and its independent authority before joining the protected group. */
    public AuditCentral(PostgreSqlAuditEventStore store, Authority authority) {
        this(store, authority, new CentralCapacity(net.fhirfactory.harmonia.kleio.core.AuditTiming.supplied(),
                0, 1, () -> true));
    }

    /** Use immutable, independently fenced shares when several instances serve the same target. */
    public AuditCentral(PostgreSqlAuditEventStore store, Authority authority, CentralCapacity capacity) {
        this.capacity = Objects.requireNonNull(capacity);
        this.store = Objects.requireNonNull(store);
        this.authority = Objects.requireNonNull(authority);
    }

    /** A withheld receipt leaves a possibly committed operation pending at its producer. */
    @Override
    public AuditPersistenceResult establish(UUID member, byte[] binding, AuditParcel source) {
        return process(member, binding, source, false);
    }

    /** Require the import admission path before comparing or establishing the historical occurrence. */
    @Override
    public AuditPersistenceResult importJournal(UUID member, byte[] binding, AuditParcel source) {
        return process(member, binding, source, true);
    }

    /** The purpose selects an enforcing boundary. It never supplies a grant. */
    private AuditPersistenceResult process(UUID member, byte[] binding, AuditParcel source, boolean importing) {
        Objects.requireNonNull(member);
        java.util.function.Supplier<Admission> current = () -> importing
                ? authority.admitJournal(member, source) : authority.admit(member, source);
        long start = System.nanoTime();
        var admission = current.get();
        if (importing != (admission.evidence() != null
                && admission.evidence().pathway() == AuditEnforcement.Path.JOURNAL_IMPORT)) {
            throw new SecurityException("Incorrect audit purpose");
        }
        if (!MessageDigest.isEqual(admission.operation().binding(), binding)) {
            throw new SecurityException("Unverified audit binding");
        }
        var work = authority.workload(member, admission, source);
        var bytes = source.getInformation().getContent().getInlineByteLength().orElse(0);
        if (System.nanoTime() - start >= capacity.validationNanos()) {
            return AuditPersistenceResult.unresolved(source.getIdentifier(), AuditPersistenceResult.FailureCode.DISPATCH_FULL);
        }
        AuditPersistenceResult result;
        try (var ticket = capacity.enter(work, bytes)) {
            if (ticket == null) {
                return AuditPersistenceResult.unresolved(source.getIdentifier(), AuditPersistenceResult.FailureCode.DISPATCH_FULL);
            }
            ticket.check();
            result = store.establishChecked(source, admission.detector(), admission.operation(), admission.evidence(),
                    ticket, () -> {
                        ticket.check();
                        if (!admission.equals(current.get()) || work != authority.workload(member, admission, source)) {
                            throw new SecurityException("Changed audit admission");
                        }
                    });
        }
        if (result.persistedParcel().isPresent()
                && !authority.confirm(member, admission, result.persistedParcel().orElseThrow())) {
            throw new SecurityException("Audit confirmation withheld");
        }
        return result;
    }
}
