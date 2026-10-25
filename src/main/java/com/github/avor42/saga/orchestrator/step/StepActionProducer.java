package com.github.avor42.saga.orchestrator.step;

import com.github.avor42.saga.orchestrator.model.StepAction;
import com.github.avor42.saga.orchestrator.model.enums.StepActionType;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public abstract class StepActionProducer<N, ID, S> {

    public abstract N getSagaName();

    public abstract S getSupportedStep();

    public abstract StepActionType getActionType();

    public final void produce(ID sagaId) {
        StepAction<N, ID, S> stepAction = new StepAction<>(getSagaName(), sagaId, getSupportedStep(), getActionType());
        produce(stepAction);
    }

    protected abstract void produce(StepAction<N, ID, S> stepAction);

}
