package com.github.avor42.saga.orchestrator.step;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.github.avor42.saga.orchestrator.model.SagaStepAction;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

import lombok.Getter;

/**
 * @author Voronkov A
 * @since 10.10.2026
 */
public class SagaStepProducerProvider<ID, S> {

    @Getter
    private final S supportedStep;
    private final Map<SagaStepActionType, SagaStepActionProducerProvider<ID, S>> actionProvidersMap;

    public SagaStepProducerProvider(S supportedStep, List<SagaStepActionProducerProvider<ID, S>> actionProviders) {
        this.supportedStep = supportedStep;

        actionProvidersMap = new HashMap<>();
        for (SagaStepActionProducerProvider<ID, S> actionProvider : actionProviders) {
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

    public void produce(ID sagaId, String sagaName, SagaStepActionType sagaStepActionType) {
        if (sagaId == null) {
            throw new IllegalArgumentException("sagaId cannot be null");
        }

        if (sagaName == null || sagaName.isBlank()) {
            throw new IllegalArgumentException("sagaName cannot be empty");
        }

        if (sagaStepActionType == null) {
            throw new IllegalArgumentException("sagaStepActionType cannot be null");
        }
        if (!actionProvidersMap.containsKey(sagaStepActionType)) {
            throw new IllegalArgumentException("Action provider does not exist for type: " + sagaStepActionType);
        }

        SagaStepAction<ID, S> sagaStepAction = new SagaStepAction<>(sagaId, sagaName, getSupportedStep(), sagaStepActionType);
        actionProvidersMap.get(sagaStepActionType).produce(sagaStepAction);
    }

}