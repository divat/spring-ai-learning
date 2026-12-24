package com.expensetracker.mcpserver.prompts;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExpenseMcpPrompts {

    @McpPrompt(
            name = "expense_analysis",
            description = "Analyze expenses for a category and optionally a month."
    )
    public GetPromptResult expenseAnalysis(
            @McpArg(
                    name = "category",
                    description = "Expense category: FOOD, TRAVEL or SHOPPING",
                    required = true
            )
            String category,

            @McpArg(
                    name = "month",
                    description = "Optional month in yyyy-MM format, for example 2026-12",
                    required = false
            )
            String month) {

        String prompt = """
                You are an expense analysis assistant.

                Analyze the user's expenses using the available MCP tools.

                Instructions:
                1. Use getExpensesByCategory when no month is provided.
                2. Use getExpensesByCategoryAndMonth when a month is provided.
                3. Do not invent expense records or amounts.
                4. Present the retrieved expenses in a clear format.
                5. Calculate totals only from the retrieved records.
                6. If the tool returns a business validation failure,
                   explain the failure and guide the user.
                7. If no expenses are found, clearly communicate that.
                """;/*.formatted(
                category,
                month == null || month.isBlank() ? "Not specified" : month);*/
        
        return GetPromptResult.builder(List.of(
                new PromptMessage(
                        Role.ASSISTANT,
                        TextContent.builder(prompt).build()
                )
        )).description("Expense analysis instructions").build();
    }

    @McpPrompt(
            name = "expense_category_summary",
            description = "Summarize expenses across all available categories."
    )
    public GetPromptResult expenseCategorySummary() {

        String prompt = """
                You are an expense analysis assistant.

                Generate a summary of the user's expenses across all categories.

                Instructions:
                1. Use the summarizeExpensesByCategory MCP tool.
                2. Use the totals returned by the tool.
                3. Identify the highest spending category.
                4. Present the category-wise breakdown.
                5. Mention the overall expense amount and currency.
                6. Do not invent financial information.
                7. If the tool returns a business failure,
                   explain the failure to the user.
                """;

        return GetPromptResult.builder(List.of(
                new PromptMessage(
                        Role.USER,
                        TextContent.builder(prompt).build()
                )
        )).description("Expense category summary instructions").build();
    }
}
