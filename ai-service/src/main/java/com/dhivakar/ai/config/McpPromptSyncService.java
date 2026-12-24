package com.dhivakar.ai.config;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class McpPromptSyncService implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(McpPromptSyncService.class);

    private final List<McpSyncClient> mcpClients;

    private final McpPromptRegistry promptRegistry;

    public McpPromptSyncService(
            List<McpSyncClient> mcpClients,
            McpPromptRegistry promptRegistry) {

        this.mcpClients = mcpClients;
        this.promptRegistry = promptRegistry;
    }

    @Override
    public void run(ApplicationArguments args) {

        synchronizePrompts();
    }

    public void synchronizePrompts() {

        for (McpSyncClient client : mcpClients) {

            String serverName = client.getServerInfo().name();

            try {

                McpSchema.ListPromptsResult result =
                        client.listPrompts();

                List<McpSchema.Prompt> prompts =
                        result.prompts();

                promptRegistry.replaceServerPrompts(
                        serverName,
                        prompts
                );

                log.info(
                        "Synchronized {} prompts from MCP Server: {}",
                        prompts.size(),
                        serverName
                );

                prompts.forEach(prompt ->
                        log.info(
                                "Discovered prompt: {} from server: {}",
                                prompt.name(),
                                serverName
                        )
                );

            } catch (Exception exception) {

                log.error(
                        "Failed to synchronize prompts from MCP Server: {}",
                        serverName,
                        exception
                );
            }
        }
    }
}