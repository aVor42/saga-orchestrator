package com.github.avor42.saga.orchestrator.kafka.model;

/**
 * @author Voronkov A
 * @since 29.11.2026
 */
public record SagaStepActionKafkaHeaders(
        String sagaName,
        String sagaId,
        String step,
        String actionType
) {

}
