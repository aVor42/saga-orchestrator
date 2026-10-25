package com.github.avor42.saga.orchestrator.step;

import com.github.avor42.saga.orchestrator.model.SagaStepAction;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public interface SagaStepActionProducerProvider<ID, S> {

    S getSupportedStep();

    SagaStepActionType getActionType();

    void produce(SagaStepAction<ID, S> sagaStepAction);

}
