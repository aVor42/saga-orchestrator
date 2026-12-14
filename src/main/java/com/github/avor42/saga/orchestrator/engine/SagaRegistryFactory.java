package com.github.avor42.saga.orchestrator.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.github.avor42.saga.orchestrator.machine.StepMachine;
import com.github.avor42.saga.orchestrator.mapper.SagaPropertiesMapper;
import com.github.avor42.saga.orchestrator.model.SagaEngineProperties;
import com.github.avor42.saga.orchestrator.model.SagaProperties;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;
import com.github.avor42.saga.orchestrator.step.SagaStepActionProducerProvider;
import com.github.avor42.saga.orchestrator.step.SagaStepProducerProvider;
import com.github.avor42.saga.orchestrator.step.SagaStepProducerProvidersRegistry;

/**
 * @author Voronkov A
 * @since 01.11.2026
 */
public class SagaRegistryFactory<N, ID, S> {

    private final SagaPropertiesMapper<N, ID, S> sagaPropertiesMapper = new SagaPropertiesMapper<>();

    public SagaRegistry<N, ID, S> create(List<SagaProperties<N, ID, S>> sagasProperties,
            List<SagaStepActionProducerProvider<N, ID, S>> stepActionsProviders) {
        if (sagasProperties == null) {
            throw new IllegalArgumentException("SagaProperties cannot be null");
        }

        if (stepActionsProviders == null) {
            throw new IllegalArgumentException("SagaStepActionsProviders cannot be null");
        }

        Map<N, List<SagaStepActionProducerProvider<N, ID, S>>> sagaNameActionsProvidersMap = stepActionsProviders.stream()
                .collect(Collectors.groupingBy(SagaStepActionProducerProvider::getSagaName));

        List<SagaEngine<N, ID, S>> sagaEngines = new ArrayList<>();
        for (SagaProperties<N, ID, S> sagaProperties : sagasProperties) {
            N name = sagaProperties.getSagaName();
            if (!sagaNameActionsProvidersMap.containsKey(name)) {
                throw new IllegalStateException("No actions providers for saga: " + name);
            }

            SagaEngine<N, ID, S> sagaEngine = createSagaEngine(sagaProperties, sagaNameActionsProvidersMap.get(name));
            sagaEngines.add(sagaEngine);
        }

        return new SagaRegistry<>(sagaEngines);
    }

    private SagaEngine<N, ID, S> createSagaEngine(SagaProperties<N, ID, S> sagaProperties, List<SagaStepActionProducerProvider<N, ID, S>> stepActionsProviders) {
        SagaStepProducerProvidersRegistry<N, ID, S> stepProducerProvidersRegistry = createSagaStepProducerProvidersRegistry(sagaProperties, stepActionsProviders);
        SagaEngineProperties<N, ID, S> sagaEngineProperties = sagaPropertiesMapper.map(sagaProperties, stepProducerProvidersRegistry);
        return new SagaEngine<>(sagaEngineProperties);
    }

    private SagaStepProducerProvidersRegistry<N, ID, S> createSagaStepProducerProvidersRegistry(SagaProperties<N, ID, S> sagaProperties,
            List<SagaStepActionProducerProvider<N, ID, S>> stepActionsProviders) {
        StepMachine<S> stepMachine = sagaProperties.getStepMachine();

        Map<S, List<SagaStepActionProducerProvider<N, ID, S>>> stepActionsMap = stepActionsProviders.stream()
                .collect(Collectors.groupingBy(SagaStepActionProducerProvider::getSupportedStep));

        List<SagaStepProducerProvider<N, ID, S>> stepProducerProviders = new ArrayList<>();
        S currentStep = stepMachine.getFirstStep();
        boolean mustContinue = true;
        while (mustContinue) {
            if (!stepActionsMap.containsKey(currentStep)) {
                throw new IllegalStateException("No actions providers for saga step (sagaName="
                        + sagaProperties.getSagaName() + ", sagaStep=" + currentStep + ")");
            }

            stepProducerProviders.add(createSagaStepProducerProvider(currentStep, stepActionsMap.get(currentStep)));

            if (stepMachine.isLastStep(currentStep)) {
                mustContinue = false;
            } else {
                currentStep = stepMachine.getNextStep(currentStep);
            }
        }

        return new SagaStepProducerProvidersRegistry<>(stepProducerProviders);
    }

    private SagaStepProducerProvider<N, ID, S> createSagaStepProducerProvider(S sagaStep,
            List<SagaStepActionProducerProvider<N, ID, S>> actionProviders) {
        SagaStepActionProducerProvider<N, ID, S> executionProvider = null;
        SagaStepActionProducerProvider<N, ID, S> compensationProvider = null;
        for (SagaStepActionProducerProvider<N, ID, S> actionProvider : actionProviders) {
            if (actionProvider.getActionType() == SagaStepActionType.EXECUTION) {
                if (executionProvider != null) {
                    throw new IllegalStateException("Duplicate execution action provider for saga step (sagaStep=" + sagaStep + ")");
                }
                executionProvider = actionProvider;
            } else if (actionProvider.getActionType() == SagaStepActionType.COMPENSATION) {
                if (compensationProvider != null) {
                    throw new IllegalStateException("Duplicate compensation action provider for saga step (sagaStep=" + sagaStep + ")");
                }
                compensationProvider = actionProvider;
            }
        }

        if (executionProvider == null) {
            throw new IllegalStateException("Not exists execution action provider for saga step (sagaStep=" + sagaStep + ")");
        }
        if (compensationProvider == null) {
            throw new IllegalStateException("Not exists compensation action provider for saga step (sagaStep=" + sagaStep + ")");
        }

        return new SagaStepProducerProvider<>(sagaStep, List.of(executionProvider, compensationProvider));
    }

}
