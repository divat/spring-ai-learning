package com.expensetracker.mcpserver.resources;

import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExpenseMcpResources {

    @McpResource(
            uri = "expense://categories",
            name = "Expense Categories",
            description = "Returns the supported expense categories."
    )
    public List<String> getExpenseCategories() {
        return List.of("FOOD", "TRAVEL", "SHOPPING");
    }
}
