/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Evaluate independently authenticated host facts at dispatch and again at Central.
 * No dispatch decision is a grant to Central. The protected evidence reference
 * must resolve to the complete original facts, policy, scope and provenance
 * under audit retention. Neither the submission nor its priority supplies facts.
 */
public final class AuditEnforcement {
    private AuditEnforcement() { }

    /** Only the affected capability in the current operational scope is considered. */
    public enum Capability { AVAILABLE, DEGRADED, UNKNOWN, FUNCTIONALLY_UNAVAILABLE }
    /** A missing adjudication is distinct from an explicit denial that remains in force. */
    public enum Verdict { PERMIT, DENY, UNAVAILABLE }
    /** Only independently established architectural or still-valid policy obligations can qualify for exception. */
    public enum Obligation { OPTIONAL, ARCHITECTURAL, VALID_POLICY }
    /** Identifies which enforcement evidence the writer must preserve with the original event. */
    public enum Path { SUBMISSION, JOURNAL_IMPORT, EXCEPTIONAL }

    /** Host-derived evidence. Validity is already clipped to all supporting evidence and clock uncertainty. */
    public record Facts(UUID evidence, Instant validUntil, Capability capability, Verdict verdict,
                        Obligation obligation, boolean verifiedProducer, boolean operationalPermission,
                        boolean completeBinding, boolean applicableDenial, boolean applicableProvider,
                        boolean authorisedJournal, boolean verifiedHistoricalCustody) {
        /** Require a traceable determination with explicit expiry even when the authority is unavailable. */
        public Facts {
            Objects.requireNonNull(evidence);
            Objects.requireNonNull(validUntil);
            Objects.requireNonNull(capability);
            Objects.requireNonNull(verdict);
            Objects.requireNonNull(obligation);
        }

        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Protected audit enforcement facts"; }
    }

    /** The host derives import purpose from the authenticated interaction, never a submitted flag. */
    public static Path check(Facts facts, boolean importing, Instant now) {
        if (!now.isBefore(facts.validUntil()) || !facts.verifiedProducer() || !facts.operationalPermission()
                || !facts.completeBinding() || facts.applicableDenial() || facts.verdict() == Verdict.DENY) {
            throw new SecurityException("Audit capture withheld");
        }
        if (facts.verdict() == Verdict.PERMIT && facts.applicableProvider()
                && facts.capability() != Capability.FUNCTIONALLY_UNAVAILABLE) {
            if (!importing) {
                return Path.SUBMISSION;
            }
            if (facts.authorisedJournal() && facts.verifiedHistoricalCustody()) {
                return Path.JOURNAL_IMPORT;
            }
        }
        if (!importing && facts.verdict() == Verdict.UNAVAILABLE && !facts.applicableProvider()
                && facts.capability() == Capability.FUNCTIONALLY_UNAVAILABLE
                && facts.obligation() != Obligation.OPTIONAL) {
            return Path.EXCEPTIONAL;
        }
        throw new SecurityException("Unverified audit authority");
    }

    /** These protected references describe establishment, outside the original assertion and its Value. */
    public record Evidence(UUID dispatchReference, UUID establishmentReference, Path pathway) {
        /** Neither enforcement boundary can stand in for the other when proving eligibility. */
        public Evidence {
            Objects.requireNonNull(dispatchReference);
            Objects.requireNonNull(establishmentReference);
            Objects.requireNonNull(pathway);
        }

        /** Return the fixed dispatch, establishment and pathway order used by the Context fingerprint. */
        public List<String> fields() {
            return List.of(dispatchReference.toString(), establishmentReference.toString(), pathway.name());
        }

        /** Reject noncanonical references and extra fields to prevent reinterpretation during retrieval. */
        public static Evidence decode(String[] raw) {
            var evidence = new Evidence(UUID.fromString(raw[0]), UUID.fromString(raw[1]), Path.valueOf(raw[2]));
            if (!evidence.fields().equals(List.of(raw))) {
                throw new IllegalArgumentException("Noncanonical enforcement evidence");
            }
            return evidence;
        }

        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Protected audit decision references"; }
    }
}
