
package com.dhivakar.ai.service.mcp;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;

import com.dhivakar.ai.config.McpPromptRegistry;

import io.modelcontextprotocol.spec.McpSchema;

@Service
public class McpChatOrchestrationService {

    private final ChatClient chatClient;
    private final McpToolVectorStoreService vectorStoreService;
    private final McpToolCallbackResolver callbackResolver;
    private final McpPromptRegistry mcpPromptRegistry;

    public McpChatOrchestrationService(
            ChatClient.Builder chatClientBuilder,
            McpToolVectorStoreService vectorStoreService,
            McpToolCallbackResolver callbackResolver,
            McpPromptRegistry mcpPromptRegistry) {

        this.chatClient = chatClientBuilder.build();
        this.vectorStoreService = vectorStoreService;
        this.callbackResolver = callbackResolver;
        this.mcpPromptRegistry = mcpPromptRegistry;
    }

    public String ask(String question) {

        // 1. Retrieve relevant tool definitions from pgvector.
        List<Document> documents =
                vectorStoreService.searchTools(question, 5);

        // 2. Resolve retrieved documents to executable callbacks.
        ToolCallback[] callbacks =
                callbackResolver.resolve(documents);

        McpSchema.Prompt prompt =
        mcpPromptRegistry.get(
                "expense-mcp-server",
                "expense_analysis"
        );


        // 3. Send only relevant callbacks to the LLM.
        if (callbacks.length == 0) {
            return chatClient.prompt()
                    .user(question)
                    .call()
                    .content();
        }

        // 4. LLM selects tools, Spring AI executes them,
        //    and the LLM generates the final response.
        return chatClient.prompt()
                .user(question)
                .tools((Object[])callbacks)
                .call()
                .content();
    }
}
