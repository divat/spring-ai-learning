package com.expensetracker.mcpserver.tools;

import org.springframework.ai.tool.annotation.Tool;

public class DynamicExpenseTools {

    @Tool(description = "Get expenses for a given category")
    public String getExpensesByCategory(String category) {

        // Later, call Expense Service REST API here.
        return "Expenses for category: " + category;
    }

    @Tool(description = "Get the total expense for a given month")
    public String getMonthlyExpenseTotal(String month) {

        return "Total expenses for month: " + month;
    }

}
