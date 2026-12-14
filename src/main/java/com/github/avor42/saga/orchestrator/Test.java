package com.github.avor42.saga.orchestrator;

import java.util.List;
import java.util.UUID;

import com.github.avor42.saga.orchestrator.engine.SagaRegistry;
import com.github.avor42.saga.orchestrator.engine.SagaRegistryFactory;

/**
 * @author Voronkov A
 * @since 06.11.2026
 */
public class Test {

    public SagaRegistry<String, UUID, String> test() {
        SagaRegistryFactory<String, UUID, String> factory = new SagaRegistryFactory<>();
        return factory.create(List.of(), List.of());
    }

    public void test2() {
        test().get("").handleActionReply();
    }

}
