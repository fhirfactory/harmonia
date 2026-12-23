/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kleio.core;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.fhirfactory.harmonia.model.core.information.entity.InformationUnit;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.InformationRepresentation;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;

/**
 * One authenticated producer operating under normal authority. Bind permission
 * to this producer's live processing gate and submission-specific Themis decision.
 * Neither a caller-selected priority nor a caller-supplied Topic is trusted input
 * to the source owner's classification and obligation decision. Exceptional
 * establishment and journal recovery have separate enforcement boundaries.
 */
public final class NormalAuditHost implements AuditAgent.Host {
    /** The owner must resolve the exact revision and any source-specific restrictions. */
    @FunctionalInterface
    public interface Source {
        /** Verify the exact input independently of the requested dispatch instructions. */
        AuditAgent.Decision inspect(InformationUnit unit, InformationRepresentation representation);

        /** Resolve historical bytes only when the source owner supports governed retrieval. */
        default Optional<byte[]> historical(InformationUnit unit) { return Optional.empty(); }
    }

    private final SoftwareComponentInstanceReference identity;
    private final AuditAgent.Configuration settings;
    private final BooleanSupplier permission;
    private final Source source;

    /** Bind dependencies at host assembly time. No component can inherit another's defaults. */
    public NormalAuditHost(SoftwareComponentInstanceReference identity, AuditAgent.Configuration settings,
                           BooleanSupplier permission, Source source) {
        this.identity = Objects.requireNonNull(identity);
        this.settings = Objects.requireNonNull(settings);
        this.permission = Objects.requireNonNull(permission);
        this.source = Objects.requireNonNull(source);
    }

    /** Require the complete versioned, case-sensitive reference including the instance UUID. */
    @Override public AuditAgent.Configuration configuration(SoftwareComponentInstanceReference component) {
        if (!identity.toCanonicalString().equals(component.toCanonicalString())) {
            throw new SecurityException("Foreign audit configuration");
        }
        return settings;
    }

    /** A missing decision propagates as uncertainty through the Agent. Never infer permission from priority. */
    @Override public AuditAgent.Decision decide(SoftwareComponentInstanceReference component, InformationUnit unit,
            InformationRepresentation representation, Topic supplied, AuditPriority requested) {
        configuration(component);
        if (!permission.getAsBoolean()) {
            return new AuditAgent.Decision(AuditAgent.Obligation.DENIED, null, false, List.of());
        }
        return Objects.requireNonNull(source.inspect(unit, representation));
    }

    /** Re-evaluate current permission before accessing protected content through its owner. */
    @Override public Optional<byte[]> historicalBytes(InformationUnit unit) {
        return permission.getAsBoolean() ? source.historical(Objects.requireNonNull(unit)) : Optional.empty();
    }
}
