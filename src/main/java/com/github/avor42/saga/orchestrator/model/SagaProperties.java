package com.github.avor42.saga.orchestrator.model;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.github.avor42.saga.orchestrator.machine.StepMachine;
import com.github.avor42.saga.orchestrator.service.SagaService;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public interface SagaProperties<N, ID, S> {

    N getSagaName();

    StepMachine<S> getStepMachine();

    SagaService<ID, S> getSagaService();

    default Optional<Consumer<ID>> getSagaCompletedHandler() {
        return Optional.empty();
    }

    default Optional<Consumer<ID>> getSagaCompensationCompletedHandler() {
        return Optional.empty();
    }

    default Optional<BiConsumer<ID, S>> getCompensationFailureHandler() {
        return Optional.empty();
    }

}
