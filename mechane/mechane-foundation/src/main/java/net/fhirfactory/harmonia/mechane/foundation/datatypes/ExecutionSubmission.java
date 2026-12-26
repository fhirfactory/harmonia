/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.datatypes;

import java.util.concurrent.Future;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * A single activation. The result becomes final only after actual termination.
 * Use the bound management view to cancel. The result itself is read-only.
 * @param <V> result type
 * @param instance managed Thread Instance
 * @param result eventual outcome, including failure or confirmed cancellation
 */
public record ExecutionSubmission<V>(Topic instance, Future<V> result) {}
