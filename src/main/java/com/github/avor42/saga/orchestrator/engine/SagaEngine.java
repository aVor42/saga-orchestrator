package com.github.avor42.saga.orchestrator.engine;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.avor42.saga.orchestrator.machine.StepMachine;
import com.github.avor42.saga.orchestrator.model.SagaEngineProperties;
import com.github.avor42.saga.orchestrator.model.SagaStepActionReply;
import com.github.avor42.saga.orchestrator.model.enums.SagaStatus;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionStatus;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;
import com.github.avor42.saga.orchestrator.service.SagaService;

/**
 * @author Voronkov A
 * @since 10.10.2026
 */
public class SagaEngine<N, ID, S> {

    private final SagaEngineProperties<N, ID, S> properties;

    private final Logger log = LoggerFactory.getLogger(getClass());

    SagaEngine(SagaEngineProperties<N, ID, S> properties) {
        this.properties = properties;
    }

    public N getName() {
        return properties.name();
    }

    public void startSaga(ID sagaId) {
        if (sagaId == null) {
            throw new IllegalArgumentException("sagaId must not be null");
        }

        S firstStep = properties.stepMachine().getFirstStep();

        executeStep(sagaId, firstStep);
    }

    public void handleActionReply(SagaStepActionReply<N, ID, S> sagaStepActionReply) {
        if (sagaStepActionReply == null) {
            throw new IllegalArgumentException("SagaStepActionReply must not be null");
        }

        SagaStepActionType type = sagaStepActionReply.type();
        if (type == null) {
            throw new IllegalArgumentException("SagaStepActionReply.type must not be null");
        }

        SagaStepActionStatus status = sagaStepActionReply.status();
        if (status == null) {
            throw new IllegalArgumentException("SagaStepActionReply.status must not be null");
        }

        if (type == SagaStepActionType.EXECUTION) {
            handleExecutionReply(sagaStepActionReply);
        } else if (type == SagaStepActionType.COMPENSATION) {
            handleCompensationReply(sagaStepActionReply);
        } else {
            throw new IllegalStateException("Can't process reply. Unknown action type: " + type);
        }
    }

    private void notifyCompensationCompleted(ID sagaId) {
        properties.sagaCompensationCompletedHandler()
                .ifPresent(handler -> handler.accept(sagaId));
    }

    private void notifySagaCompleted(ID sagaId) {
        properties.sagaCompletedHandler()
                .ifPresent(handler -> handler.accept(sagaId));
    }

    private void handleCompensationFailure(ID sagaId, S step) {
        properties.compensationFailureHandler()
                .ifPresent(handler -> handler.accept(sagaId, step));
    }

    private void handleExecutionReply(SagaStepActionReply<N, ID, S> sagaStepActionReply) {
        ID sagaId = sagaStepActionReply.sagaId();
        S replyStep = sagaStepActionReply.step();
        S savedStep = properties.sagaService().getStep(sagaStepActionReply.sagaId());
        if (!Objects.equals(replyStep, savedStep)) {
            throw new IllegalStateException(
                    "Saga step mismatch for saga (name=" + properties.name() + ", id=" + sagaId + ")"
                            + ": saved step " + savedStep
                            + ", but received reply for step " + replyStep
            );
        }

        SagaStepActionStatus status = sagaStepActionReply.status();
        if (SagaStepActionStatus.SUCCESS.equals(status)) {
            advanceToNextStep(sagaId, replyStep);
        } else if (SagaStepActionStatus.FAILURE.equals(status)) {
            compensatePreviousStep(sagaId, replyStep);
        } else {
            throw new IllegalStateException("Can't process reply. Unknown action reply status: " + status + " for " + sagaStepActionReply);
        }
    }

    private void advanceToNextStep(ID sagaId, S step) {
        StepMachine<S> stepMachine = properties.stepMachine();
        SagaService<ID, S> sagaService = properties.sagaService();
        if (stepMachine.isLastStep(step)) {
            sagaService.setStepAndStatus(sagaId, step, SagaStatus.COMPLETED);
            notifySagaCompleted(sagaId);
        } else {
            S nextStep = stepMachine.getNextStep(step);
            executeStep(sagaId, nextStep);
        }
    }

    private void executeStep(ID sagaId, S step) {
        properties.sagaService().setStepAndStatus(sagaId, step, SagaStatus.IN_PROGRESS);
        try {
            properties.stepProvidersRegistry().getStepProducerProvider(step)
                    .produce(sagaId, SagaStepActionType.EXECUTION);
        } catch (Exception e) {
            log.error("Error executing saga (name={}, id={}) step {}", properties.name(), sagaId, step, e);
            compensatePreviousStep(sagaId, step);
        }
    }

    private void handleCompensationReply(SagaStepActionReply<N, ID, S> sagaStepActionReply) {
        ID sagaId = sagaStepActionReply.sagaId();
        S step = sagaStepActionReply.step();

        SagaStepActionStatus status = sagaStepActionReply.status();
        if (status == SagaStepActionStatus.SUCCESS) {
            compensatePreviousStep(sagaId, step);
        } else if (status == SagaStepActionStatus.FAILURE) {
            handleCompensationFailure(sagaId, step);
        } else {
            throw new IllegalStateException("Can't process reply. Unknown action reply status: " + status + " for " + sagaStepActionReply);
        }
    }

    private void compensatePreviousStep(ID sagaId, S step) {
        StepMachine<S> stepMachine = properties.stepMachine();
        SagaService<ID, S> sagaService = properties.sagaService();
        if (stepMachine.isFirstStep(step)) {
            sagaService.setStatus(sagaId, SagaStatus.FAILED);
            notifyCompensationCompleted(sagaId);
            return;
        }

        S previousStep = stepMachine.getPreviousStep(step);
        compensateStep(sagaId, previousStep);
    }

    private void compensateStep(ID sagaId, S step) {
        try {
            properties.stepProvidersRegistry().getStepProducerProvider(step)
                    .produce(sagaId, SagaStepActionType.COMPENSATION);
        } catch (Exception e) {
            log.error("Error compensating saga (name={}, id={}) step {}", properties.name(), sagaId, step, e);
            compensatePreviousStep(sagaId, step);
        }
    }

}
