package com.github.avor42.saga.orchestrator.model;

import com.github.avor42.saga.orchestrator.model.enums.StepActionStatus;
import com.github.avor42.saga.orchestrator.model.enums.StepActionType;

/**
 * @author Voronkov A
 * @since 10.10.2026
 */
public record StepActionReply<N, ID, S>(
        N sagaName,
        ID sagaId,
        S step,
        StepActionType type,
        StepActionStatus status
) {

}
