package com.dhivakar.ai.service.mcp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

@Service
public class McpToolCallbackRefreshService {

    private static final Logger log =
            LoggerFactory.getLogger(McpToolCallbackRefreshService.class);

    private final SyncMcpToolCallbackProvider toolCallbackProvider;

    public McpToolCallbackRefreshService(
            SyncMcpToolCallbackProvider toolCallbackProvider) {
        this.toolCallbackProvider = toolCallbackProvider;
    }

    public synchronized ToolCallback[] refreshCallbacks() {

        log.info("Invalidating existing MCP tool callback cache");

        toolCallbackProvider.invalidateCache();

        log.info("Discovering latest MCP tools");

        ToolCallback[] callbacks =
                toolCallbackProvider.getToolCallbacks();

        log.info("MCP tool discovery completed. Total tools: {}",
                callbacks.length);

        for (ToolCallback callback : callbacks) {
            log.info("Discovered MCP tool: {}",
                    callback.getToolDefinition().name());
        }

        return callbacks;
    }
}