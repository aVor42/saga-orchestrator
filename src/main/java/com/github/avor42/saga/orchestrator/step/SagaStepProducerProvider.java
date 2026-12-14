package com.github.avor42.saga.orchestrator.step;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

import lombok.Getter;

/**
 * @author Voronkov A
 * @since 10.10.2026
 */
public class SagaStepProducerProvider<N, ID, S> {

    @Getter
    private final S supportedStep;
    private final Map<SagaStepActionType, SagaStepActionProducerProvider<N, ID, S>> actionProvidersMap;

    public SagaStepProducerProvider(S supportedStep, List<SagaStepActionProducerProvider<N, ID, S>> actionProviders) {
        this.supportedStep = supportedStep;

        actionProvidersMap = new HashMap<>();
        for (SagaStepActionProducerProvider<N, ID, S> actionProvider : actionProviders) {
            if (!Objects.equals(getSupportedStep(), actionProvider.getSupportedStep())) {
                throw new IllegalArgumentException("Provide action provider with unsupported step. Expected: " + getSupportedStep()
                        + ", actual: " + actionProvider.getSupportedStep());
            }

            SagaStepActionType actionType = actionProvider.getActionType();
            if (actionType == null) {
                throw new IllegalArgumentException("ActionProvider " + actionProvider + " has no supported action type");
            }

            if (actionProvidersMap.containsKey(actionType)) {
                throw new IllegalArgumentException("Action provider already exists for type: " + actionType);
            }
            actionProvidersMap.put(actionType, actionProvider);
        }
    }

    public void produce(ID sagaId, SagaStepActionType sagaStepActionType) {
        if (sagaId == null) {
            throw new IllegalArgumentException("sagaId cannot be null");
        }

        if (sagaStepActionType == null) {
            throw new IllegalArgumentException("sagaStepActionType cannot be null");
        }
        if (!actionProvidersMap.containsKey(sagaStepActionType)) {
            throw new IllegalArgumentException("Action provider does not exist for type: " + sagaStepActionType);
        }

        actionProvidersMap.get(sagaStepActionType).produce(sagaId);
    }

}