package com.github.avor42.saga.orchestrator.kafka.serializer;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * @author Voronkov A
 * @since 25.10.2026
 */
public class StringKafkaHeaderValueSerializer implements KafkaHeaderValueSerializer<String> {

    private static final Charset CHARSET = StandardCharsets.UTF_8;

    @Override
    public byte[] serialize(String value) {
        if (value == null) {
            return null;
        }

        return value.getBytes(CHARSET);
    }

    @Override
    public String deserialize(byte[] bytes) {
        if (bytes == null) {
            return null;
        }

        return new String(bytes, CHARSET);
    }

}
