/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.datatypes;

import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum;

/**
 * Aggregate dimensions shared across invocations. Execution Instance belongs
 * only to live inspection and diagnostic events, never to this key.
 * @param plant plant Instance
 * @param category capacity allocation
 * @param owner component Instance
 * @param role purpose shared by concurrent invocations
 */
public record ExecutionDimensions(Topic plant, ThreadCategoryEnum category, Topic owner, Topic role) {}
