package com.dhivakar.ai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class ExpenseTools {

    @Tool(name = "getExpenseSummary",
      description = "Retrieves the total expenses for a category and month.")
    public String getExpenseSummary(
        @ToolParam(description = "Expense category, such as FOOD or TRAVEL")
        String category, 
        @ToolParam(description = "Month in YYYY-MM format")
        String month
    ) {
        System.out.println("Executing getExpenseSummary");
        // Temporary implementation for understanding tool calling.
        // Later, this will call the actual Expense Service API.
        return """
                {
                    "category": "%s",
                    "month": "%s",
                    "totalAmount": 8500,
                    "currency": "INR"
                }
                """.formatted(category, month);
    }

   /* @Tool(name = "getExpenseForMonth",
        description = """
            Retrieves individual expense transactions for a
        specified category and month.

        Use this tool when the user asks to see, list, or
        review their individual expenses or transactions.
        Do not use it when the user only asks for the
        total amount spent.
        """
    )
    public String getExpenseForMonth(
        @ToolParam(description = "Expense category, such as FOOD or TRAVEL")
        String category, 
        @ToolParam(description = "Month in YYYY-MM format")
        String month
    ) {
        System.out.println("Executing getExpenseForMonth");
        // Temporary implementation for understanding tool calling.
        // Later, this will call the actual Expense Service API.
        return """
                {
                    "category": "%s",
                    "month": "%s",
                    "totalAmount": 5000,
                    "currency": "INR"
                }
                """.formatted(category, month);
    }*/

}
