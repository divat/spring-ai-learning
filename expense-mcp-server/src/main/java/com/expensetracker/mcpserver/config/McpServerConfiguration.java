package com.expensetracker.mcpserver.config;

import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;

import org.springframework.ai.mcp.customizer.McpServerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpServerConfiguration {

    @Bean
    public McpServerCustomizer<McpServer.SyncSpecification<?>> resourceSubscriptionCustomizer() {
        return server -> server.capabilities(
                ServerCapabilities.builder()
                        .resources(true, true)
                        .tools(true)
                        .prompts(true)
                        .build()
        );
    }
}