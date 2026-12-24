package com.dhivakar.ai.service.mcp;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.mcp.client.common.autoconfigure.properties.McpClientCommonProperties.Toolcallback;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

@Service
public class McpToolCallbackResolver {

    private final McpToolCallbackRegistry callbackRegistry;

    public McpToolCallbackResolver(McpToolCallbackRegistry callbackRegistry) {
        this.callbackRegistry = callbackRegistry;
    }

    public ToolCallback[] resolve(List<Document> documents) {

        // Extract tool names returned by pgvector.
        Set<String> toolNames = documents.stream()
            .map(document -> 
                    (String)document.getMetadata().get("toolName")
            )
            .filter(name -> name != null && !name.isBlank())
            .collect(Collectors.toSet());

        // Get cached callbacks from the provider.
        ToolCallback[] availableCallbacks =
                callbackRegistry.getCallbacks();
        
        return Arrays.stream(availableCallbacks)
                .filter(callback ->
                    toolNames.contains(callback.getToolDefinition().name())
                )
                .toArray(ToolCallback[]::new);


    }

}
