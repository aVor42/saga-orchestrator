package com.github.avor42.saga.orchestrator.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.avor42.saga.orchestrator.kafka.model.SagaStepActionKafkaHeaders;
import com.github.avor42.saga.orchestrator.model.SagaStepAction;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;
import com.github.avor42.saga.orchestrator.step.SagaStepActionProducerProvider;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public abstract class SagaStepActionKafkaProducerProvider<N, ID, S, V> extends SagaStepActionProducerProvider<N, ID, S> {

    protected final SagaStepActionKafkaHeaderFiller headerFiller = new DefaultSagaStepActionKafkaHeaderFiller();

    @Override
    public void produce(SagaStepAction<N, ID, S> sagaStepAction) {
        ProducerRecord<ID, V> producerRecord =
                new ProducerRecord<>(getTopic(), sagaStepAction.sagaId(), getMessagePayload(sagaStepAction));
        fillHeaders(producerRecord, sagaStepAction);
        produceToKafka(producerRecord);
    }

    protected abstract String getTopic();

    protected abstract V getMessagePayload(SagaStepAction<N, ID, S> sagaStepAction);

    protected abstract void produceToKafka(ProducerRecord<ID, V> producerRecord);

    protected abstract SagaStepActionKafkaHeaders serializeHeaders(SagaStepAction<N, ID, S> sagaStepAction);

    private void fillHeaders(ProducerRecord<ID, V> producerRecord, SagaStepAction<N, ID, S> sagaStepAction) {
        SagaStepActionKafkaHeaders sagaStepActionKafkaHeaders = serializeHeaders(sagaStepAction);
        headerFiller.fillHeaders(producerRecord, sagaStepActionKafkaHeaders);
    }

}
