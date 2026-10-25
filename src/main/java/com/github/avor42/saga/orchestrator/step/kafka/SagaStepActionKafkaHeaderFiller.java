package com.github.avor42.saga.orchestrator.step.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;

import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public interface SagaStepActionKafkaHeaderFiller<ID, S> {

    void fillHeaders(ProducerRecord<ID, ?> producerRecord, String sagaName, ID sagaId, S step, SagaStepActionType actionType);

}
