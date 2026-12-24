package com.dhivakar.ai.controller.mcp;

import com.dhivakar.ai.service.mcp.McpChatOrchestrationService;
import com.dhivakar.ai.service.mcp.McpToolSyncService;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mcp")
public class McpController {

    private final McpChatOrchestrationService mcpChatOrchestrationService;
    private final McpToolSyncService syncService;

    public McpController(McpChatOrchestrationService mcpChatOrchestrationService, McpToolSyncService syncService) {
        this.mcpChatOrchestrationService = mcpChatOrchestrationService;
        this.syncService = syncService;
    }

    @PostMapping("/chat")
    public String getMcpExpenseResponse(@RequestBody Map<String, String> userQuestion) {

        return mcpChatOrchestrationService.ask(userQuestion.get("message"));
    }

    @PostMapping("/tools/synchronize")
    public ResponseEntity<String> synchronizeTools() {

        syncService.synchronizeTools();

        return ResponseEntity.ok(
                "MCP tools synchronized successfully"
        );
    }
}
