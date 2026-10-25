package com.github.avor42.saga.orchestrator.mapper;

import com.github.avor42.saga.orchestrator.model.SagaEngineProperties;
import com.github.avor42.saga.orchestrator.model.SagaProperties;
import com.github.avor42.saga.orchestrator.step.StepProducersRegistry;

/**
 * @author Voronkov A
 * @since 06.11.2026
 */
public class SagaPropertiesMapper<N, ID, S> {

    public SagaEngineProperties<N, ID, S> map(SagaProperties<N, ID, S> sagaProperties,
            StepProducersRegistry<N, ID, S> stepProducersRegistry) {
        return new SagaEngineProperties<>(
                sagaProperties.getSagaName(),
                sagaProperties.getStepMachine(),
                sagaProperties.getSagaService(),
                stepProducersRegistry,
                sagaProperties.getSagaCompletedHandler(),
                sagaProperties.getSagaCompensationCompletedHandler(),
                sagaProperties.getCompensationFailureHandler()
        );
    }

}
