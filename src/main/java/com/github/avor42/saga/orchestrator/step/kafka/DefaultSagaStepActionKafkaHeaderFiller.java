package com.github.avor42.saga.orchestrator.step.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Headers;

import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public class DefaultSagaStepActionKafkaHeaderFiller<ID, S> implements SagaStepActionKafkaHeaderFiller<ID, S> {

    protected final KafkaHeaderValueSerializer<String> valueSerializer = new StringKafkaHeaderValueSerializer();

    @Override
    public void fillHeaders(ProducerRecord<ID, ?> producerRecord, String sagaName, ID sagaId, S step, SagaStepActionType actionType) {
        Headers headers = producerRecord.headers();
        headers.add("saga-name", valueSerializer.serialize(sagaName));
        headers.add("saga-id", valueSerializer.serialize(sagaId.toString()));
        headers.add("saga-step", valueSerializer.serialize(step.toString()));
        headers.add("saga-action-type", valueSerializer.serialize(actionType.toString()));
    }

}
