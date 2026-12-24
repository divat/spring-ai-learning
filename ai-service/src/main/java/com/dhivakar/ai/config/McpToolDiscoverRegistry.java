
package com.dhivakar.ai.config;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.dhivakar.ai.service.mcp.McpToolCallbackResolver;
import com.dhivakar.ai.service.mcp.McpToolVectorStoreService;

@Component
public class McpToolDiscoverRegistry /*implements ApplicationRunner*/ {

    private static final String SERVER_NAME = "expense-mcp-server";

    private final SyncMcpToolCallbackProvider toolCallbackProvider;
    private final McpToolVectorStoreService vectorStoreService;
   // private final VectorStore vectorStore;
   private final McpToolCallbackResolver callbackResolver;

    public McpToolDiscoverRegistry(
            SyncMcpToolCallbackProvider toolCallbackProvider,
            McpToolVectorStoreService vectorStoreService,
            McpToolCallbackResolver callbackResolver) {

        this.toolCallbackProvider = toolCallbackProvider;
        this.vectorStoreService = vectorStoreService;
        this.callbackResolver = callbackResolver;
    }

   
    public void run(ApplicationArguments args) {

        // Check if "--reset-db" was typed when starting the app
        /*if (args.containsOption("reset-mcp-db")) {
            System.out.println("Wiping database and inserting test users...");
            vectorStore.delete(SERVER_NAME);
        } else {
            System.out.println("Normal startup: keeping existing data.");
        }*/

        System.out.println("\n========== MCP TOOL DISCOVERY STARTED ==========\n");

        // Discover tools from connected MCP servers
        ToolCallback[] callbacks =
                toolCallbackProvider.getToolCallbacks();

        System.out.println("Discovered MCP Tools: " + callbacks.length);

        // Register each discovered tool in the vector store
        for (ToolCallback callback : callbacks) {

            ToolDefinition definition = callback.getToolDefinition();

            String toolName = definition.name();
            String description = definition.description();
            String inputSchema = definition.inputSchema();

            System.out.println("------------------------------------------");
            System.out.println("Tool Name: " + toolName);
            System.out.println("Description: " + description);

           /* vectorStoreService.registerTool(
                    SERVER_NAME,
                    toolName,
                    description,
                    inputSchema
            ); */
        }

        System.out.println("\n========== MCP TOOL REGISTRATION COMPLETED ==========\n");

        // Temporary semantic retrieval tests
        //testSearch("Show my food expenses");

        testSearch("Show my food expenses");

        //testSearch("Give me a breakdown of spending by category");*/
    }

    private void testSearch(String question) {

        System.out.println("\nUser Question: " + question);

        List<Document> results =
                vectorStoreService.searchTools(question, 3);

        ToolCallback[] callbacks = callbackResolver.resolve(results);
        for (ToolCallback callback : callbacks) {
            ToolDefinition definition = callback.getToolDefinition();
            System.out.println("Tool callback for user question :: " +definition.name());
        }



        results.forEach(document -> {
            System.out.println("--------------------------------");
            System.out.println("Tool Name: " +
                    document.getMetadata().get("toolName"));
            System.out.println("Server: " +
                    document.getMetadata().get("serverName"));
            System.out.println("Content: " + document.getText());
        });
    }
}
