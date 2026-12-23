package net.fhirfactory.harmonia.model.cim;

/** A lightweight navigation clue that never resolves managed information itself. */
public sealed interface InternalReference permits Local, Snapshot, Current {
}