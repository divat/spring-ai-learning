package com.expensetracker.mcpserver.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.expensetracker.mcpserver.service.DynamicToolRegistrationService;

import io.modelcontextprotocol.server.McpSyncServer;

@RestController
@RequestMapping("/api/admin/mcp/tools")
public class McpToolAdminController {

    
    //public final DynamicToolRegistrationService registrationService;
    public final McpSyncServer mcpSyncServer;

    public McpToolAdminController(McpSyncServer mcpSyncServer) {
        this.mcpSyncServer = mcpSyncServer;
    }

    @PostMapping("/notify-change")
    public ResponseEntity<String> notifyToolsChanged() {
        mcpSyncServer.notifyToolsListChanged();

        return ResponseEntity.ok(
                "MCP tool-list-change notification triggered"
        );
    }

}
