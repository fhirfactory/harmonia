package net.fhirfactory.harmonia.model.cim;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;

/** One occurrence of a coded assertion and its optional qualifications. */
public final class DataConceptAspect {
    private final Coding meaning;
    private InternalReference context;
    private InternalReference evidence;
    private Period effective;
    private OffsetDateTime assertedAt;
    private OffsetDateTime assessedAt;

    public DataConceptAspect(Coding meaning) {
        this.meaning = Objects.requireNonNull(meaning, "meaning");
        Objects.requireNonNull(meaning.code(), "meaning.code");
    }

    public Coding meaning() {
        return meaning;
    }

    public Optional<InternalReference> context() {
        return Optional.ofNullable(context);
    }

    public void setContext(InternalReference context) {
        this.context = context;
    }

    public Optional<InternalReference> evidence() {
        return Optional.ofNullable(evidence);
    }

    public void setEvidence(InternalReference evidence) {
        this.evidence = evidence;
    }

    public Optional<Period> effective() {
        return Optional.ofNullable(effective);
    }

    public void setEffective(Period effective) {
        this.effective = effective;
    }

    public Optional<OffsetDateTime> assertedAt() {
        return Optional.ofNullable(assertedAt);
    }

    public void setAssertedAt(OffsetDateTime assertedAt) {
        this.assertedAt = assertedAt;
    }

    public Optional<OffsetDateTime> assessedAt() {
        return Optional.ofNullable(assessedAt);
    }

    public void setAssessedAt(OffsetDateTime assessedAt) {
        this.assessedAt = assessedAt;
    }

    /** Returns referenced qualifications in declaration order, retaining duplicates. */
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