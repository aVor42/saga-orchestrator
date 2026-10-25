package com.github.avor42.saga.orchestrator.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;

import com.github.avor42.saga.orchestrator.kafka.model.StepActionKafkaHeaders;
import com.github.avor42.saga.orchestrator.model.StepAction;
import com.github.avor42.saga.orchestrator.step.StepActionProducer;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public abstract class StepActionKafkaProducer<N, ID, S, V> extends StepActionProducer<N, ID, S> {

    protected final StepActionKafkaHeaderFiller headerFiller = new DefaultStepActionKafkaHeaderAdapter();

    @Override
    public void produce(StepAction<N, ID, S> stepAction) {
        ProducerRecord<ID, V> producerRecord =
                new ProducerRecord<>(getTopic(), stepAction.sagaId(), getMessagePayload(stepAction));
        fillHeaders(producerRecord, stepAction);
        produceToKafka(producerRecord);
    }

    protected abstract String getTopic();

    protected abstract V getMessagePayload(StepAction<N, ID, S> stepAction);

    protected abstract void produceToKafka(ProducerRecord<ID, V> producerRecord);

    protected abstract StepActionKafkaHeaders serializeHeaders(StepAction<N, ID, S> stepAction);

    private void fillHeaders(ProducerRecord<ID, V> producerRecord, StepAction<N, ID, S> stepAction) {
        StepActionKafkaHeaders stepActionKafkaHeaders = serializeHeaders(stepAction);
        headerFiller.fillHeaders(producerRecord, stepActionKafkaHeaders);
    }

}
