package com.github.avor42.saga.orchestrator.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import com.github.avor42.saga.orchestrator.engine.SagaRegistry;
import com.github.avor42.saga.orchestrator.kafka.model.StepActionKafkaHeaders;
import com.github.avor42.saga.orchestrator.model.StepActionReply;
import com.github.avor42.saga.orchestrator.model.enums.StepActionStatus;
import com.github.avor42.saga.orchestrator.model.enums.StepActionType;

/**
 * @author Voronkov A
 * @since 01.12.2026
 */
public abstract class StepActionReplyKafkaHandler<N, ID, S, V> {

    private final SagaRegistry<N, ID, S> sagaRegistry;
    private final StepActionKafkaHeaderExtractor headerExtractor = new DefaultStepActionKafkaHeaderAdapter();

    public StepActionReplyKafkaHandler(SagaRegistry<N, ID, S> sagaRegistry) {
        this.sagaRegistry = sagaRegistry;
    }

    public void handle(ConsumerRecord<ID, V> consumerRecord) {
        StepActionKafkaHeaders stepActionKafkaHeaders = headerExtractor.extractHeaders(consumerRecord);
        String serializedName = stepActionKafkaHeaders.sagaName();
        String serializedId = stepActionKafkaHeaders.sagaId();
        String serializedStep = stepActionKafkaHeaders.step();
        String serializedActionType = stepActionKafkaHeaders.actionType();

        StepActionReply<N, ID, S> reply = new StepActionReply<>(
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

    protected StepActionType deserializeStepActionType(String serializedActionType) {
        return StepActionType.valueOf(serializedActionType);
    }

    protected abstract StepActionStatus mapStatus(V replyValue);

}
