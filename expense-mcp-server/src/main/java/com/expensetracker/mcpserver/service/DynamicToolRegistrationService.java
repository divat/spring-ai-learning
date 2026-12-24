package com.expensetracker.mcpserver.service;

import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import com.expensetracker.mcpserver.tools.DynamicExpenseTools;

import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;

import java.util.List;


@Service
public class DynamicToolRegistrationService {

    private final McpSyncServer mcpSyncServer;

    public DynamicToolRegistrationService(McpSyncServer mcpSyncServer) {
        this.mcpSyncServer = mcpSyncServer;
    }

    public void registerExpenseTools() {

        ToolCallback[] callbacks = ToolCallbacks.from(new DynamicExpenseTools());

        List<SyncToolSpecification> specifications =
                McpToolUtils.toSyncToolSpecifications(callbacks);

        specifications.forEach(mcpSyncServer::addTool);

        mcpSyncServer.notifyToolsListChanged();
    }
}