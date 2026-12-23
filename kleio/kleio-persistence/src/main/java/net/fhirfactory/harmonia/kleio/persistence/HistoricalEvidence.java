/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.persistence;

import java.net.URI;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;

/**
 * Owner-supplied historical evidence service. It must independently verify the
 * current permission, source, revision, provenance, markings and retention
 * guarantee. Never resolve a producer URI directly or accept a caller's proof.
 * Empty means that no durable history is guaranteed and verified inline bytes
 * must be retained. Throw on uncertain authority or an unavailable decision.
 */
public interface HistoricalEvidence {
    /** Select at capture using the authenticated operation and exact source state. */
    Optional<Binding> select(AuditParcel source);

    /** Authorise and resolve the pinned historical state again, never the latest version. */
    Resolution resolve(Binding binding);

    /** Only independently verified owner length can narrow the reservation for a historical read. */
    default java.util.OptionalLong length(Binding binding) { return java.util.OptionalLong.empty(); }

    /** Streaming owners should enforce the byte budget before materialising any historical content. */
    default Resolution resolve(Binding binding, long maximumBytes) {
        Resolution result = resolve(binding);
        if (result.bytes.length > maximumBytes) throw new CentralCapacity.Pressure();
        return result;
    }

    /** Recheck identity and actual bytes before copying them into Kleio custody. */
    default byte[] verified(Binding binding, String checksum) {
        return verify(binding, checksum, resolve(binding), Long.MAX_VALUE);
    }

    /** A participating writer owns a fixed execution share until even a late owner call has returned. */
    static byte[] charged(HistoricalEvidence owner, Binding binding, String checksum, CentralCapacity.Ticket ticket) {
        if (ticket == null) return owner.verified(binding, checksum);
        return ticket.resolve(owner.length(binding), maximum ->
                verify(binding, checksum, owner.resolve(binding, maximum), maximum));
    }

    /** Reject inaccurate owner sizing even when the provider overrides the bounded resolution method. */
    private static byte[] verify(Binding binding, String checksum, Resolution result, long maximum) {
        if (result.bytes.length > maximum) throw new CentralCapacity.Pressure();
        if (!result.binding().equals(binding) || !AuditParcelContent.checksum(result.bytes).equals(checksum))
            throw new IllegalStateException("Historical evidence mismatch");
        return result.bytes();
    }

    /** The provider reports its independently observed binding alongside defensive copies of source bytes. */
    record Resolution(Binding binding, byte[] bytes) {
        /** Snapshot resolved bytes so later provider changes cannot alter the evidence being checked. */
        public Resolution {
            Objects.requireNonNull(binding);
            bytes = bytes.clone();
        }

        /** Return an isolated copy so a caller cannot mutate the resolved evidence. */
        @Override public byte[] bytes() { return bytes.clone(); }
        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Historical resolution"; }
    }

    /**
     * Immutable owner attestation. IU identity and Managed Revision travel together.
     * A native version belongs only to a version-specific FHIR URL. An immutable
     * identifier is a protected UUID URN. The proof identifies the owner's durable
     * non-replacement and retrieval guarantee, scoped to the required interval.
     */
    record Binding(URI target, String source, UUID unit, Long revision, String nativeVersion,
                   Instant sourceTime, String provenance, String proof, Instant requiredUntil,
                   Instant guaranteedUntil, boolean originalInline) {
        /** Reject incomplete retention, mismatched version forms and mutable target identifiers. */
        public Binding {
            Objects.requireNonNull(sourceTime);
            if (source.isBlank() || provenance.isBlank() || proof.isBlank()
                    || (unit == null) != (revision == null) || revision != null && revision < 0
                    || guaranteedUntil.isBefore(requiredUntil) || !requiredUntil.isAfter(sourceTime)
                    || target.getUserInfo() != null || target.getFragment() != null || target.getQuery() != null) {
                throw new IllegalArgumentException("Incomplete historical binding");
            }
            if (nativeVersion == null) {
                String text = target.toString();
                if (!text.startsWith("urn:uuid:") || !text.equals("urn:uuid:" + UUID.fromString(text.substring(9)))) {
                    throw new IllegalArgumentException("Invalid immutable identifier");
                }
            } else if (!"https".equals(target.getScheme()) || target.getHost() == null
                    || !nativeVersion.matches("[A-Za-z0-9.-]{1,64}")
                    || !target.normalize().equals(target)
                    || !target.getRawPath().matches(".*/[A-Z][A-Za-z0-9]*/[A-Za-z0-9.-]{1,64}/_history/"
                            + java.util.regex.Pattern.quote(nativeVersion))) {
                throw new IllegalArgumentException("Invalid version-specific historical reference");
            }
        }

        /** Match the original carrier, exact locator and, when present, supplied bytes. */
        void check(AuditParcel parcel, byte[] bytes, Instant now) {
            var content = parcel.getInformation().getContent();
            if (!requiredUntil.isAfter(now) || originalInline != content.isInline()
                    || (originalInline ? !Arrays.equals(bytes, content.getData().orElseThrow())
                            : !target.toString().equals(content.getReference().orElseThrow().toString()))) {
                throw new IllegalArgumentException("Source and historical proof differ");
            }
        }

        /** Exact ordered fields shared by SQL and the length-prefixed Context fingerprint. */
        List<String> fields() {
            return List.of(target.toString(), source, Objects.toString(unit, ""), Objects.toString(revision, ""),
                    Objects.toString(nativeVersion, ""), sourceTime.toString(), provenance, proof,
                    requiredUntil.toString(), guaranteedUntil.toString(), Boolean.toString(originalInline));
        }

        /** Reject noncanonical or incomplete stored attestations before any external lookup. */
        static Binding decode(String[] fields) {
            var binding = new Binding(URI.create(fields[0]), fields[1],
                    fields[2].isEmpty() ? null : UUID.fromString(fields[2]),
                    fields[3].isEmpty() ? null : Long.valueOf(fields[3]),
                    fields[4].isEmpty() ? null : fields[4], Instant.parse(fields[5]), fields[6], fields[7],
                    Instant.parse(fields[8]), Instant.parse(fields[9]), Boolean.parseBoolean(fields[10]));
            if (!binding.fields().equals(Arrays.asList(fields))) {
                throw new IllegalArgumentException("Noncanonical historical binding");
            }
            return binding;
        }

        /** Omit protected contents and references from incidental diagnostic rendering. */
        @Override public String toString() { return "Protected historical binding"; }
    }
}
