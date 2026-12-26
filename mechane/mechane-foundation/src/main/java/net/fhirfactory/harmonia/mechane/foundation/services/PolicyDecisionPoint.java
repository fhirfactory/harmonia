/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.mechane.foundation.services;

import net.fhirfactory.harmonia.mechane.foundation.valuesets.ExecutionOperationEnum;
import net.fhirfactory.harmonia.model.configuration.ProcessingPlantConfiguration;
import net.fhirfactory.harmonia.model.core.naming.Topic;

/**
 * Themis policy decisions. The plant enforces startup decisions and component enforcement remains local.
 * Lifecycle calls must be bounded and throw on incomplete work. Shutdown must
 * accommodate partial initialisation. Providers must safeguard outstanding
 * obligations, including durable retention and recovery where required. Throw
 * on unconfirmed completion even when recovery has been arranged.
 */
public interface PolicyDecisionPoint {
    /**
     * Prepare local decision services and instrumentation without granting operational permission.
     * @param configuration resolved local plant settings
     * @throws IllegalStateException if setup cannot be confirmed
     */
    void initialise(ProcessingPlantConfiguration configuration);

    /**
     * Evaluates startup in the applicable security context, defaulting to denial.
     * @param plant requesting Instance
     * @param configuration reconciled effective settings
     * @return true only for an explicit grant to start this instance
     * @throws IllegalStateException if no reliable decision can be obtained
     */
    boolean permitsStartup(Topic plant, ProcessingPlantConfiguration configuration);

    /**
     * Evaluate one cross-component action in the established security context.
     * Existing bindings deny until they explicitly implement this decision.
     * @param caller authenticated local component Instance
     * @param owner actual owner from the managed registration
     * @param execution managed Thread Instance
     * @param operation proposed action, never a blanket grant
     * @return true only for an explicit grant
     */
    default boolean permitsExecution(Topic caller, Topic owner, Topic execution, ExecutionOperationEnum operation) {
        return false;
    }

    /**
     * Release authorisation resources at stage 04 after Camel termination.
     * @throws IllegalStateException if shutdown cannot be confirmed
     */
    void shutdown();
}
