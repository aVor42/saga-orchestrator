package com.github.avor42.saga.orchestrator.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;

import com.github.avor42.saga.orchestrator.kafka.model.SagaStepActionKafkaHeaders;
import com.github.avor42.saga.orchestrator.kafka.serializer.KafkaHeaderValueSerializer;
import com.github.avor42.saga.orchestrator.kafka.serializer.StringKafkaHeaderValueSerializer;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public class DefaultSagaStepActionKafkaHeaderFiller implements SagaStepActionKafkaHeaderFiller, SagaStepActionKafkaHeaderExtractor {

    protected final KafkaHeaderValueSerializer<String> valueSerializer = new StringKafkaHeaderValueSerializer();

    @Override
    public void fillHeaders(ProducerRecord<?, ?> producerRecord, SagaStepActionKafkaHeaders sagaStepActionKafkaHeaders) {
        if (producerRecord == null) {
            throw new IllegalArgumentException("Producer record must not null");
        }

        if (sagaStepActionKafkaHeaders == null) {
            throw new IllegalArgumentException("sagaStepActionKafkaHeaders must not null");
        }

        Headers headers = producerRecord.headers();
        headers.add("saga-name", valueSerializer.serialize(sagaStepActionKafkaHeaders.sagaName()));
        headers.add("saga-id", valueSerializer.serialize(sagaStepActionKafkaHeaders.sagaId()));
        headers.add("saga-step", valueSerializer.serialize(sagaStepActionKafkaHeaders.step()));
        headers.add("saga-action-type", valueSerializer.serialize(sagaStepActionKafkaHeaders.actionType()));
    }

    @Override
    public SagaStepActionKafkaHeaders extractHeaders(ConsumerRecord<?, ?> producerRecord) {
        if (producerRecord == null) {
            throw new IllegalArgumentException("producer record must not be null");
        }

        Headers headers = producerRecord.headers();
        return new SagaStepActionKafkaHeaders(
                extractHeader(headers, "saga-name"),
                extractHeader(headers, "saga-id"),
                extractHeader(headers, "saga-step"),
                extractHeader(headers, "saga-action-type")
        );
    }

    private String extractHeader(Headers headers, String headerName) {
        Header header = headers.lastHeader(headerName);
        if (header == null) {
            throw new IllegalStateException("Header not found: " + headerName);
        }

        byte[] bytes = header.value();
        if (bytes == null) {
            throw new IllegalStateException("Header value must not be null: " + headerName);
        }

        return valueSerializer.deserialize(bytes);
    }

}
