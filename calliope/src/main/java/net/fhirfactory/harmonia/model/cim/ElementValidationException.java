package net.fhirfactory.harmonia.model.cim;

public final class ElementValidationException extends RuntimeException {
    public enum Reason {
        CONTAINMENT_CYCLE,
        SHARED_CONTAINMENT,
        DUPLICATE_LOCAL_IDENTIFIER,
        UNRESOLVED_LOCAL_REFERENCE,
        DUPLICATE_DIGEST_SEQUENCE
    }

    private final Reason reason;

    public ElementValidationException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}