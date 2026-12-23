/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.model.cim;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;

/**
 * One occurrence of a coded assertion attached to an element, with optional context, evidence, and temporal
 * qualifications.
 */
public final class DataConceptAspect {
    /** Required coded meaning of this assertion. */
    private final Coding meaning;
    /** Optional reference to the context in which this assertion applies. */
    private InternalReference context;
    /** Optional reference to evidence supporting this assertion. */
    private InternalReference evidence;
    /** Optional period during which this assertion applies. */
    private Period effective;
    /** Optional instant at which the assertion was made. */
    private OffsetDateTime assertedAt;
    /** Optional instant at which the assertion was assessed. */
    private OffsetDateTime assessedAt;

    /** Creates an assertion occurrence with a coded meaning.
     * @param meaning coding that identifies the asserted concept
     * @throws NullPointerException if {@code meaning} or its code is {@code null}
     */
    public DataConceptAspect(Coding meaning) {
        this.meaning = Objects.requireNonNull(meaning, "meaning");
        Objects.requireNonNull(meaning.code(), "meaning.code");
    }

    /** Returns the required coded meaning.
     * @return assertion coding with a non-null code
     */
    public Coding meaning() {
        return meaning;
    }

    /** Returns the contextual reference, when supplied.
     * @return context reference or empty
     */
    public Optional<InternalReference> context() {
        return Optional.ofNullable(context);
    }

    /** Sets the contextual reference; {@code null} clears it.
     * @param context reference to the context of this assertion, or {@code null}
     */
    public void setContext(InternalReference context) {
        this.context = context;
    }

    /** Returns the supporting-evidence reference, when supplied.
     * @return evidence reference or empty
     */
    public Optional<InternalReference> evidence() {
        return Optional.ofNullable(evidence);
    }

    /** Sets the supporting-evidence reference; {@code null} clears it.
     * @param evidence reference to evidence for this assertion, or {@code null}
     */
    public void setEvidence(InternalReference evidence) {
        this.evidence = evidence;
    }

    /** Returns the period during which this assertion applies, when supplied.
     * @return effective period or empty
     */
    public Optional<Period> effective() {
        return Optional.ofNullable(effective);
    }

    /** Sets the applicability period; {@code null} clears it.
     * @param effective period during which this assertion applies, or {@code null}
     */
    public void setEffective(Period effective) {
        this.effective = effective;
    }

    /** Returns the assertion timestamp, when supplied.
     * @return assertion instant or empty
     */
    public Optional<OffsetDateTime> assertedAt() {
        return Optional.ofNullable(assertedAt);
    }

    /** Sets the time at which this assertion was made; {@code null} clears it.
     * @param assertedAt assertion instant, or {@code null}
     */
    public void setAssertedAt(OffsetDateTime assertedAt) {
        this.assertedAt = assertedAt;
    }

    /** Returns the assessment timestamp, when supplied.
     * @return assessment instant or empty
     */
    public Optional<OffsetDateTime> assessedAt() {
        return Optional.ofNullable(assessedAt);
    }

    /** Sets the time at which this assertion was assessed; {@code null} clears it.
     * @param assessedAt assessment instant, or {@code null}
     */
    public void setAssessedAt(OffsetDateTime assessedAt) {
        this.assessedAt = assessedAt;
    }

    /** Returns referenced qualifications in declaration order, retaining duplicates.
     * @return immutable references containing context first and evidence second when present
     */
    public List<InternalReference> references() {
        List<InternalReference> references = new ArrayList<>(2);
        if (context != null) {
            references.add(context);
        }
        if (evidence != null) {
            references.add(evidence);
        }
        return List.copyOf(references);
    }
}