package com.github.avor42.saga.orchestrator.model;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.github.avor42.saga.orchestrator.machine.StepMachine;
import com.github.avor42.saga.orchestrator.service.SagaService;
import com.github.avor42.saga.orchestrator.step.StepProducersRegistry;

/**
 * @author Voronkov A
 * @since 01.11.2026
 */
public record SagaEngineProperties<N, ID, S>(
        N name,
        StepMachine<S> stepMachine,
        SagaService<ID, S> sagaService,
        StepProducersRegistry<N, ID, S> stepProducersRegistry,
        Optional<Consumer<ID>> sagaCompletedHandler,
        Optional<Consumer<ID>> sagaCompensationCompletedHandler,
        Optional<BiConsumer<ID, S>> sagaCompensationFailureHandler
) {

}
