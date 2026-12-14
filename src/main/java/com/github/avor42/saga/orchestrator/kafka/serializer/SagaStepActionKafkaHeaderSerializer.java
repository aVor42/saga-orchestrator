package com.github.avor42.saga.orchestrator.kafka.serializer;

import com.github.avor42.saga.orchestrator.model.enums.SagaStepActionType;

/**
 * @author Voronkov A
 * @since 21.11.2026
 */
public abstract class SagaStepActionKafkaHeaderSerializer<N, ID, S> {

    public abstract String serializeSagaName(N name);

    public abstract N deserializeSagaName(String name);

    public abstract String serializeSagaId(ID id);

    public abstract ID deserializeSagaId(String id);

    public abstract String serializeSagaStep(S step);

    public abstract S deserializeSagaStep(String step);

    public String serializeActionType(SagaStepActionType actionType){
	if(actionType == null) {
		throw new IllegalArgumentException("actionType must not be null");
	}
	return actionType.toString();
    }

    public SagaStepActionType deserializeActionType(String actionType) {
        if(actionType == null || actionType.isBlank()) {
            throw new IllegalArgumentException("actionType must not be null or empty");
        }

        return SagaStepActionType.valueOf(actionType);
    }
}
