package com.github.avor42.saga.orchestrator.kafka;

import com.github.avor42.saga.orchestrator.engine.SagaRegistry;

/**
 * @author Voronkov A
 * @since 01.12.2026
 */
public class SagaStepActionReplyKafkaHandler<N, ID, S> {

    private final SagaRegistry<N, ID, S> sagaRegistry;

    public SagaStepActionReplyKafkaHandler(SagaRegistry<N, ID, S> sagaRegistry) {
        this.sagaRegistry = sagaRegistry;
    }

    public void handle(N sagaName, ConsumerRecord<ID, >) {
        sagaRegistry.get(sagaName).handleActionReply()
    }

}
