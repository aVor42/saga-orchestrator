package com.github.avor42.saga.orchestrator.step.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.avor42.saga.orchestrator.model.SagaStepAction;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;
import com.github.avor42.saga.orchestrator.step.SagaStepActionProducerProvider;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public abstract class SagaStepActionKafkaProducerProvider<ID, S> implements SagaStepActionProducerProvider<ID, S> {

    protected final SagaStepActionKafkaHeaderFiller<ID, S> headerFiller = new DefaultSagaStepActionKafkaHeaderFiller<>();

    @Override
    public void produce(SagaStepAction<ID, S> sagaStepAction) {
        ProducerRecord<ID, JsonNode> producerRecord =
                new ProducerRecord<>(getTopic(), sagaStepAction.sagaId(), getMessagePayload(sagaStepAction));
        fillHeaders(producerRecord, sagaStepAction);
        produceToKafka(producerRecord);
    }

    protected abstract String getTopic();

    protected abstract JsonNode getMessagePayload(SagaStepAction<ID, S> sagaStepAction);

    protected abstract void produceToKafka(ProducerRecord<ID, JsonNode> producerRecord);

    private void fillHeaders(ProducerRecord<ID, JsonNode> producerRecord, SagaStepAction<ID, S> sagaStepAction) {
        String sagaName = sagaStepAction.sagaName();
        ID sagaId = sagaStepAction.sagaId();
        S sagaStep = sagaStepAction.step();
        SagaStepActionType actionType = sagaStepAction.type();
        headerFiller.fillHeaders(producerRecord, sagaName, sagaId, sagaStep, actionType);
    }

}
