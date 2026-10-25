package com.github.avor42.saga.orchestrator.engine;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.avor42.saga.orchestrator.machine.StepMachine;
import com.github.avor42.saga.orchestrator.model.SagaEngineProperties;
import com.github.avor42.saga.orchestrator.model.StepActionReply;
import com.github.avor42.saga.orchestrator.model.enums.SagaStatus;
import com.github.avor42.saga.orchestrator.model.enums.StepActionStatus;
import com.github.avor42.saga.orchestrator.model.enums.StepActionType;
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

    public void handleActionReply(StepActionReply<N, ID, S> stepActionReply) {
        if (stepActionReply == null) {
            throw new IllegalArgumentException("SagaStepActionReply must not be null");
        }

        StepActionType type = stepActionReply.type();
        if (type == null) {
            throw new IllegalArgumentException("SagaStepActionReply.type must not be null");
        }

        StepActionStatus status = stepActionReply.status();
        if (status == null) {
            throw new IllegalArgumentException("SagaStepActionReply.status must not be null");
        }

        if (type == StepActionType.EXECUTION) {
            handleExecutionReply(stepActionReply);
        } else if (type == StepActionType.COMPENSATION) {
            handleCompensationReply(stepActionReply);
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
        properties.sagaCompensationFailureHandler()
                .ifPresent(handler -> handler.accept(sagaId, step));
    }

    private void handleExecutionReply(StepActionReply<N, ID, S> stepActionReply) {
        ID sagaId = stepActionReply.sagaId();
        S replyStep = stepActionReply.step();
        S savedStep = properties.sagaService().getStep(stepActionReply.sagaId());
        if (!Objects.equals(replyStep, savedStep)) {
            throw new IllegalStateException(
                    "Saga step mismatch for saga (name=" + properties.name() + ", id=" + sagaId + ")"
                            + ": saved step " + savedStep
                            + ", but received reply for step " + replyStep
            );
        }

        StepActionStatus status = stepActionReply.status();
        if (StepActionStatus.SUCCESS.equals(status)) {
            advanceToNextStep(sagaId, replyStep);
        } else if (StepActionStatus.FAILURE.equals(status)) {
            compensatePreviousStep(sagaId, replyStep);
        } else {
            throw new IllegalStateException("Can't process reply. Unknown action reply status: " + status + " for " + stepActionReply);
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
            properties.stepProducersRegistry().getStepProducerProvider(step)
                    .produce(sagaId, StepActionType.EXECUTION);
        } catch (Exception e) {
            log.error("Error executing saga (name={}, id={}) step {}", properties.name(), sagaId, step, e);
            compensatePreviousStep(sagaId, step);
        }
    }

    private void handleCompensationReply(StepActionReply<N, ID, S> stepActionReply) {
        ID sagaId = stepActionReply.sagaId();
        S step = stepActionReply.step();

        StepActionStatus status = stepActionReply.status();
        if (status == StepActionStatus.SUCCESS) {
            compensatePreviousStep(sagaId, step);
        } else if (status == StepActionStatus.FAILURE) {
            handleCompensationFailure(sagaId, step);
        } else {
            throw new IllegalStateException("Can't process reply. Unknown action reply status: " + status + " for " + stepActionReply);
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
            properties.stepProducersRegistry().getStepProducerProvider(step)
                    .produce(sagaId, StepActionType.COMPENSATION);
        } catch (Exception e) {
            log.error("Error compensating saga (name={}, id={}) step {}", properties.name(), sagaId, step, e);
            compensatePreviousStep(sagaId, step);
        }
    }

}
