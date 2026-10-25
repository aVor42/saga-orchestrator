package com.github.avor42.saga.orchestrator.model;

import com.github.avor42.saga.orchestrator.machine.StepMachine;
import com.github.avor42.saga.orchestrator.service.SagaService;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public interface SagaSettings<ID, N, S> {

    N getName();

    StepMachine<S> getStepMachine();

    SagaService<ID, S> getService();

}
