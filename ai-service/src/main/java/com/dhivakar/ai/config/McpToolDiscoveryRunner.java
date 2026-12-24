package com.dhivakar.ai.config;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.dhivakar.ai.service.mcp.McpToolVectorStoreService;

@Component
public class McpToolDiscoveryRunner /*implements ApplicationRunner */{

   // private final SyncMcpToolCallbackProvider toolCallbackProvider;

    private final McpToolVectorStoreService vectorStoreService;
    

    public McpToolDiscoveryRunner(
            //SyncMcpToolCallbackProvider toolCallbackProvider,
           McpToolVectorStoreService vectorStoreService) {
        //this.toolCallbackProvider = toolCallbackProvider;
        this.vectorStoreService = vectorStoreService;
    }

   // @Override
    public void run(ApplicationArguments args) {

        // Register Tool 1
       /*  vectorStoreService.registerTool(
                "expense-mcp-server",
                "getExpensesByCategory",
                "Retrieves expenses for a given category.",
                """
                {
                  "type": "object",
                  "properties": {
                    "category": {
                      "type": "string",
                      "description": "Expense category"
                    }
                  },
                  "required": ["category"]
                }
                """
        );

        // Register Tool 2
        vectorStoreService.registerTool(
                "expense-mcp-server",
                "getExpensesByCategoryAndMonth",
                "Retrieves expenses for a given category and a specific month.",
                """
                {
                  "type": "object",
                  "properties": {
                    "category": {
                      "type": "string",
                      "description": "Expense category"
                    },
                    "month": {
                      "type": "string",
                      "description": "Month in yyyy-MM format"
                    }
                  },
                  "required": ["category", "month"]
                }
                """
        );*/

        // Register Tool 3
       /* vectorStoreService.registerTool(
                "expense-mcp-server",
                "summarizeExpensesByCategory",
                "Calculates total expenses grouped by category.",
                """
                {
                  "type": "object",
                  "properties": {}
                }
                """
        );

        System.out.println("\n========== MCP TOOL REGISTRATION COMPLETED ==========\n");

        // Test semantic retrieval
        testSearch("Show my food expenses");

        testSearch("Show my food expenses for December 2026");

        testSearch("Give me a breakdown of spending by category");


        /*System.out.println("\n========== DISCOVERED MCP TOOLS ==========");

        ToolCallback[] callbacks =
                toolCallbackProvider.getToolCallbacks();

        for (ToolCallback callback : callbacks) {
            ToolDefinition definition = callback.getToolDefinition();
            if("getExpenseById".equals(definition.name())){
                System.out.println("Testing successful execution");

                try {
                    String result = callback.call("""
                            {
                                "expenseId": 102
                            }
                            """);

                    System.out.println("Tool Response: " + result);

                } catch (Exception ex) {

                    System.out.println("Tool execution failed");
                    System.out.println("Exception type: " + ex.getClass().getName());
                    System.out.println("Exception message: " + ex.getMessage());
                }
            }*/

            /*ToolDefinition definition = callback.getToolDefinition();

            System.out.println("Tool Name: " + definition.name());
            System.out.println("Description: " + definition.description());
            System.out.println("Input Schema: " + definition.inputSchema());*/

            /*System.out.println("------------------------------------------");
        }
       System.out.println("Total MCP Tools: " + callbacks.length);
        System.out.println("==========================================\n");*/
   // }

    /*private void testSearch(String question) {

        System.out.println("\nUser Question: " + question);

        List<Document> results = vectorStoreService.searchTools(question, 3);

        results.forEach(document -> {
            System.out.println("--------------------------------");
            System.out.println("Tool Name: " +
                    document.getMetadata().get("toolName"));
            System.out.println("Server: " +
                    document.getMetadata().get("serverName"));
            System.out.println("Content: " + document.getText());
        }); */
    } 
}