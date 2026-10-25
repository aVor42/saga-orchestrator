package com.github.avor42.saga.orchestrator.step;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Voronkov A
 * @since 10.10.2026
 */
public class StepProducersRegistry<N, ID, S> {

    protected final Map<S, StepProducer<N, ID, S>> stepProducersMap;

    public StepProducersRegistry(List<StepProducer<N, ID, S>> stepProducers) {
        if (stepProducers == null) {
            throw new IllegalArgumentException("stepProducerProviders must not be null");
        }

        stepProducersMap = new HashMap<>();
        for (StepProducer<N, ID, S> stepProducerProvider : stepProducers) {
            S supportedStep = stepProducerProvider.getSupportedStep();
            if (supportedStep == null) {
                throw new IllegalStateException("StepProducerProvider " + stepProducerProvider + " has no supported step");
            }

            if (stepProducersMap.containsKey(supportedStep)) {
                throw new IllegalStateException("Duplicate supported saga step " + supportedStep + " in provider " + stepProducerProvider);
            }

            stepProducersMap.put(supportedStep, stepProducerProvider);
        }
    }

    public StepProducer<N, ID, S> getStepProducerProvider(S step) {
        if (!stepProducersMap.containsKey(step)) {
            throw new IllegalArgumentException(String.format("action %s not supported", step));
        }
        return stepProducersMap.get(step);
    }

}
