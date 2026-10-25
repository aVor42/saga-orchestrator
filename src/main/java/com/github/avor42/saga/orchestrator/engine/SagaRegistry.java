package com.github.avor42.saga.orchestrator.engine;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Voronkov A
 * @since 31.10.2026
 */
public class SagaRegistry<N, ID, S> {

    private final Map<N, SagaEngine<N, ID, S>> sagaEnginesMap;

    public SagaRegistry(List<SagaEngine<N, ID, S>> sagaEngines) {
        if (sagaEngines == null) {
            throw new IllegalArgumentException("sagaEngines must not be null");
        }

        this.sagaEnginesMap = new HashMap<>();
        for (SagaEngine<N, ID, S> sagaEngine : sagaEngines) {
            if (sagaEnginesMap.containsKey(sagaEngine.getName())) {
                throw new IllegalStateException("Duplicate saga name " + sagaEngine.getName());
            }

            sagaEnginesMap.put(sagaEngine.getName(), sagaEngine);
        }
    }

    public SagaEngine<N, ID, S> get(N name) {
        if (!sagaEnginesMap.containsKey(name)) {
            throw new IllegalArgumentException("Saga engine not found by name: " + name);
        }

        return sagaEnginesMap.get(name);
    }

}
