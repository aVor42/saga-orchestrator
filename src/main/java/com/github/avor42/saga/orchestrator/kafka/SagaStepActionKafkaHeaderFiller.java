package com.github.avor42.saga.orchestrator.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;

import com.github.avor42.saga.orchestrator.kafka.model.SagaStepActionKafkaHeaders;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public interface SagaStepActionKafkaHeaderFiller {

    void fillHeaders(ProducerRecord<?, ?> producerRecord, SagaStepActionKafkaHeaders sagaStepActionKafkaHeaders);

}
