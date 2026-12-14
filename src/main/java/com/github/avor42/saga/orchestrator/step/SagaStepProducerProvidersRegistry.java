package com.github.avor42.saga.orchestrator.step;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Voronkov A
 * @since 10.10.2026
 */
public class SagaStepProducerProvidersRegistry<N, ID, S> {

    protected final Map<S, SagaStepProducerProvider<N, ID, S>> stepProducerProvidersMap;

    public SagaStepProducerProvidersRegistry(List<SagaStepProducerProvider<N, ID, S>> stepProducerProviders) {
        if (stepProducerProviders == null) {
            throw new IllegalArgumentException("stepProducerProviders must not be null");
        }

        stepProducerProvidersMap = new HashMap<>();
        for (SagaStepProducerProvider<N, ID, S> stepProducerProvider : stepProducerProviders) {
            S supportedStep = stepProducerProvider.getSupportedStep();
            if (supportedStep == null) {
                throw new IllegalStateException("StepProducerProvider " + stepProducerProvider + " has no supported step");
            }

            if (stepProducerProvidersMap.containsKey(supportedStep)) {
                throw new IllegalStateException("Duplicate supported saga step " + supportedStep + " in provider " + stepProducerProvider);
            }

            stepProducerProvidersMap.put(supportedStep, stepProducerProvider);
        }
    }

    public SagaStepProducerProvider<N, ID, S> getStepProducerProvider(S step) {
        if (!stepProducerProvidersMap.containsKey(step)) {
            throw new IllegalArgumentException(String.format("action %s not supported", step));
        }
        return stepProducerProvidersMap.get(step);
    }

}
