package com.github.avor42.saga.orchestrator.kafka.serializer;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public interface KafkaHeaderValueSerializer<T> {

    byte[] serialize(T value);

    T deserialize(byte[] bytes);

}
