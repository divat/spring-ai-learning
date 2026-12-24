package com.dhivakar.ai.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai.routing")
public class AIModelPropertiesConfig {

    private Map<String, String> models = new HashMap<>();
    
      public Map<String, String> getModels() {
        return models;
    }

    public void setModels(Map<String, String> models) {
        this.models = models;
    }
}
