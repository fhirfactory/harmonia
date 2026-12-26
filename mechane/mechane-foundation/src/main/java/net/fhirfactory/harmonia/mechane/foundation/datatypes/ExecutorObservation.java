/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.datatypes;

import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.operations.ThreadCategoryEnum;

/**
 * Category gauges and cumulative counts since plant bootstrap.
 * @param plant local plant Instance
 * @param category independent capacity allocation
 * @param concurrency configured invocation limit
 * @param pendingCapacity configured waiting capacity
 * @param active executing invocations including unconfirmed cancellations
 * @param pending admitted work awaiting dispatch
 * @param completed all confirmed outcomes including individual periodic invocations
 * @param rejected rejected admission attempts
 * @param failed failed invocations
 * @param cancelled confirmed cancellations
 * @param timedOut timeout requests, including those awaiting termination
 */
public record ExecutorObservation(Topic plant, ThreadCategoryEnum category, int concurrency,
                                  int pendingCapacity, int active, int pending, long completed,
                                  long rejected, long failed, long cancelled, long timedOut) {}
