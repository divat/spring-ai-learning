package com.dhivakar.ai.config;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class McpPromptRegistry {

    private final Map<String, McpSchema.Prompt> prompts =
            new ConcurrentHashMap<>();

    public synchronized void replaceServerPrompts(
            String serverName,
            java.util.List<McpSchema.Prompt> serverPrompts) {

        String prefix = serverName + ":";

        // Remove previously registered prompts from this server.
        prompts.keySet().removeIf(key -> key.startsWith(prefix));

        // Register the latest prompts.
        for (McpSchema.Prompt prompt : serverPrompts) {

            String key = prefix + prompt.name();

            prompts.put(key, prompt);
        }
    }

    public McpSchema.Prompt get(
            String serverName,
            String promptName) {

        return prompts.get(serverName + ":" + promptName);
    }

    public Map<String, McpSchema.Prompt> getAll() {
        return Map.copyOf(prompts);
    }
}