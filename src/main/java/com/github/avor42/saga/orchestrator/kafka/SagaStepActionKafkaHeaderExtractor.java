package com.github.avor42.saga.orchestrator.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import com.github.avor42.saga.orchestrator.kafka.model.SagaStepActionKafkaHeaders;

/**
 * @author Voronkov A
 * @since 01.12.2026
 */
public interface SagaStepActionKafkaHeaderExtractor {

    SagaStepActionKafkaHeaders extractHeaders(ConsumerRecord<?, ?> producerRecord);

}
