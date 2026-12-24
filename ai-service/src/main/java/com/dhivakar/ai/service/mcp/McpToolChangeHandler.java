package com.dhivakar.ai.service.mcp;

import java.util.List;

import io.modelcontextprotocol.spec.McpSchema;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpToolListChanged;
import org.springframework.stereotype.Component;

@Component
public class McpToolChangeHandler {

   private  static  final Logger log = LoggerFactory.getLogger(McpToolChangeHandler.class);

    private final McpToolSyncService syncService;

    public McpToolChangeHandler(McpToolSyncService syncService) {
        this.syncService = syncService;
    }

    @McpToolListChanged(clients = "expense-mcp-server")
    public void handleToolListChanged(
            List<McpSchema.Tool> updatedTools) {

        log.info(
                "Received MCP tool-list-change notification. "
                + "Updated tools count: {}",
                updatedTools.size()
        );

        updatedTools.forEach(tool ->
                log.info("Available MCP tool: {}", tool.name())
        );

        syncService.synchronizeTools();
    }
}