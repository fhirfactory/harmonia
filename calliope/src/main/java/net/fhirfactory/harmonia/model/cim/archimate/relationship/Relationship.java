package net.fhirfactory.harmonia.model.cim.archimate.relationship;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.Element;
import net.fhirfactory.harmonia.model.cim.ElementDigest;
import net.fhirfactory.harmonia.model.cim.InternalReference;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;

/** A first-class ArchiMate edge with explicit endpoint references. */
public abstract class Relationship extends Element {
    private final InternalReference source;
    private final InternalReference target;
    private Coding sourceRole;
    private Coding targetRole;
    private Coding meaning;
    private Period effective;

    protected Relationship(InternalReference source, InternalReference target) {
        this(source, target, ElementDigest.empty());
    }

    protected Relationship(InternalReference source, InternalReference target, ElementDigest digest) {
        super(digest);
        this.source = Objects.requireNonNull(source, "source");
        this.target = Objects.requireNonNull(target, "target");
    }

    public final InternalReference source() {
        return source;
    }

    public final InternalReference target() {
        return target;
    }

    public final Optional<Coding> sourceRole() {
        return Optional.ofNullable(sourceRole);
    }

    public final void setSourceRole(Coding sourceRole) {
        this.sourceRole = sourceRole;
    }

    public final Optional<Coding> targetRole() {
        return Optional.ofNullable(targetRole);
    }

    public final void setTargetRole(Coding targetRole) {
        this.targetRole = targetRole;
    }

    public final Optional<Coding> meaning() {
        return Optional.ofNullable(meaning);
    }

    public final void setMeaning(Coding meaning) {
        this.meaning = meaning;
    }

    public final Optional<Period> effective() {
        return Optional.ofNullable(effective);
    }

    public final void setEffective(Period effective) {
        this.effective = effective;
    }

    @Override
    protected final void collectReferences(List<InternalReference> references) {
        references.add(source);
        references.add(target);
    }
}