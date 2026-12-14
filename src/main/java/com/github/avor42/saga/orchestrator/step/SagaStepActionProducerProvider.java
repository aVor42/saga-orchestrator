package com.github.avor42.saga.orchestrator.step;

import com.github.avor42.saga.orchestrator.model.SagaStepAction;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public abstract class SagaStepActionProducerProvider<N, ID, S> {

    public abstract N getSagaName();

    public abstract S getSupportedStep();

    public abstract SagaStepActionType getActionType();

    public final void produce(ID sagaId) {
        SagaStepAction<N, ID, S> sagaStepAction = new SagaStepAction<>(getSagaName(), sagaId, getSupportedStep(), getActionType());
        produce(sagaStepAction);
    }

    protected abstract void produce(SagaStepAction<N, ID, S> sagaStepAction);

}
