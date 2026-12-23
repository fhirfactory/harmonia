/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.kybernetes.agent.control;

/** Host operation class used to distinguish ingress admission from processing permission. */
public enum ProcessingWorkClass {
    /** Admission at the ingress boundary; does not grant downstream normal processing. */
    INGRESS,
    /** Work required to maintain bounded essential control or recovery paths. */
    ESSENTIAL,
    /** Ordinary processing governed by a current NORMAL grant. */
    NORMAL
}