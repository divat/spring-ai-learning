package com.dhivakar.ai.config;

import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Component;

@Component
public class AIModelRouter {

    private final AIModelPropertiesConfig properties;

    public AIModelRouter(AIModelPropertiesConfig properties) {
        this.properties = properties;
    }

    public OllamaChatOptions.Builder getModelOptions(String capability) {

        String model = properties.getModels().get(capability.toLowerCase());

        if (model == null) {
            throw new IllegalArgumentException(
                    "No model configured for capability: " + capability);
        }

        return OllamaChatOptions.builder()
                .model(model);
    }
}
