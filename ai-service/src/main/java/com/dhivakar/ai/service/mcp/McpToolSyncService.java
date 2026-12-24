package com.dhivakar.ai.service.mcp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

@Service
public class McpToolSyncService {

    private static final Logger log =
            LoggerFactory.getLogger(McpToolSyncService.class);

    private final McpToolCallbackRefreshService refreshService;
    private final McpToolCallbackRegistry callbackRegistry;
    private final McpToolVectorStoreService vectorStoreService;

    public McpToolSyncService(
            McpToolCallbackRefreshService refreshService,
            McpToolCallbackRegistry callbackRegistry,
            McpToolVectorStoreService vectorStoreService) {
        this.refreshService = refreshService;
        this.callbackRegistry = callbackRegistry;
        this.vectorStoreService = vectorStoreService;
    }

    public synchronized void synchronizeTools() {

        log.info("Starting MCP tool synchronization");

        // 1. Invalidate Spring AI's cached callbacks.
        ToolCallback[] callbackProvider =  refreshService.refreshCallbacks();

        // 2. Discover the latest tools from MCP servers.
        ToolCallback[] callbacks = callbackProvider;

        // Protect existing records from accidental deactivation
        // if discovery unexpectedly returns an empty result.
        if (callbacks.length == 0) {
            log.warn("No MCP tools discovered. Skipping synchronization.");
            return;
        }

        
        // 3. Reconcile tool definitions and embeddings.
        vectorStoreService.reconcileTools(
                "expense-mcp-server",
                callbacks
        );

        // 4. Publish the latest executable callbacks.
        callbackRegistry.update(callbacks);

        log.info(
                "MCP tool synchronization completed. Discovered {} tools",
                callbacks.length
        );
    }

}
