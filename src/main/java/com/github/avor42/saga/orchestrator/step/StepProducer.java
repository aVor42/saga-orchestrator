package com.github.avor42.saga.orchestrator.step;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.github.avor42.saga.orchestrator.model.enums.StepActionType;

import lombok.Getter;

/**
 * @author Voronkov A
 * @since 10.10.2026
 */
public class StepProducer<N, ID, S> {

    @Getter
    private final S supportedStep;
    private final Map<StepActionType, StepActionProducer<N, ID, S>> actionProvidersMap;

    public StepProducer(S supportedStep, List<StepActionProducer<N, ID, S>> actionProviders) {
        this.supportedStep = supportedStep;

        actionProvidersMap = new HashMap<>();
        for (StepActionProducer<N, ID, S> actionProvider : actionProviders) {
            if (!Objects.equals(getSupportedStep(), actionProvider.getSupportedStep())) {
                throw new IllegalArgumentException("Provide action provider with unsupported step. Expected: " + getSupportedStep()
                        + ", actual: " + actionProvider.getSupportedStep());
            }

            StepActionType actionType = actionProvider.getActionType();
            if (actionType == null) {
                throw new IllegalArgumentException("ActionProvider " + actionProvider + " has no supported action type");
            }

            if (actionProvidersMap.containsKey(actionType)) {
                throw new IllegalArgumentException("Action provider already exists for type: " + actionType);
            }
            actionProvidersMap.put(actionType, actionProvider);
        }
    }

    public void produce(ID sagaId, StepActionType stepActionType) {
        if (sagaId == null) {
            throw new IllegalArgumentException("sagaId cannot be null");
        }

        if (stepActionType == null) {
            throw new IllegalArgumentException("sagaStepActionType cannot be null");
        }
        if (!actionProvidersMap.containsKey(stepActionType)) {
            throw new IllegalArgumentException("Action provider does not exist for type: " + stepActionType);
        }

        actionProvidersMap.get(stepActionType).produce(sagaId);
    }

}