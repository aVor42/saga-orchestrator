package com.github.avor42.saga.orchestrator.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import com.github.avor42.saga.orchestrator.engine.SagaRegistry;
import com.github.avor42.saga.orchestrator.kafka.model.SagaStepActionKafkaHeaders;
import com.github.avor42.saga.orchestrator.model.SagaStepActionReply;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionStatus;
import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

/**
 * @author Voronkov A
 * @since 01.12.2026
 */
public abstract class SagaStepActionReplyKafkaHandler<N, ID, S, V> {

    private final SagaRegistry<N, ID, S> sagaRegistry;
    private final SagaStepActionKafkaHeaderExtractor headerExtractor = new DefaultSagaStepActionKafkaHeaderFiller();

    public SagaStepActionReplyKafkaHandler(SagaRegistry<N, ID, S> sagaRegistry) {
        this.sagaRegistry = sagaRegistry;
    }

    public void handle(ConsumerRecord<ID, V> consumerRecord) {
        SagaStepActionKafkaHeaders sagaStepActionKafkaHeaders = headerExtractor.extractHeaders(consumerRecord);
        String serializedName = sagaStepActionKafkaHeaders.sagaName();
        String serializedId = sagaStepActionKafkaHeaders.sagaId();
        String serializedStep = sagaStepActionKafkaHeaders.step();
        String serializedActionType = sagaStepActionKafkaHeaders.actionType();

        SagaStepActionReply<N, ID, S> reply = new SagaStepActionReply<>(
                deserializeName(serializedName),
                deserializeId(serializedId),
                deserializeStep(serializedStep),
                deserializeStepActionType(serializedActionType),
                mapStatus(consumerRecord.value())
        );

        sagaRegistry.get(reply.sagaName()).handleActionReply(reply);
    }

    protected abstract N deserializeName(String serializedName);

    protected abstract ID deserializeId(String serializedId);

    protected abstract S deserializeStep(String serializedStep);

    protected SagaStepActionType deserializeStepActionType(String serializedActionType) {
        return SagaStepActionType.valueOf(serializedActionType);
    }

    protected abstract SagaStepActionStatus mapStatus(V replyValue);

}
