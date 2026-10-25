package com.github.avor42.saga.orchestrator.model;

import com.github.avor42.saga.orchestrator.model.enums.StepActionType;

/**
 * @author Voronkov A
 * @since 11.10.2026
 */
public record StepAction<N, ID, S>(
        N sagaName,
        ID sagaId,
        S step,
        StepActionType type
) {

}
