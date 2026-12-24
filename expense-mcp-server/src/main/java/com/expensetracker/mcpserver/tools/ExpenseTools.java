package com.expensetracker.mcpserver.tools;


import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import com.expensetracker.mcpserver.dto.ExpenseMcpResponse;
import com.expensetracker.mcpserver.dto.ExpenseSummary;
import com.expensetracker.mcpserver.model.Expense;
import com.expensetracker.mcpserver.service.ExpenseMCPService;

@Component
public class ExpenseTools {

        private static final Logger logger = LoggerFactory.getLogger(ExpenseTools.class);

        private final ExpenseMCPService expenseService;

        public ExpenseTools(ExpenseMCPService expenseService) {
                this.expenseService = expenseService;
        }

        @McpTool(
                name = "getExpensesByCategory",
                description = "Retrieve all expenses for a given category. "
                        + "Supported categories are FOOD, TRAVEL and SHOPPING."
        )
        public ExpenseMcpResponse<List<Expense>> getExpensesByCategory(
                @McpToolParam(
                        description = "Expense category: FOOD, TRAVEL or SHOPPING",
                        required = true
                )
                String category) {
                logger.info("Get Expense By category tool invoked : {} ", category);
                return expenseService.getExpenseByCategory(category);
        }

        @McpTool(
                name = "getExpensesByCategoryAndMonth",
                description = "Retrieve expenses for a given category and month. "
                        + "Month must use yyyy-MM format, for example 2026-12."
        )
        public ExpenseMcpResponse<List<Expense>> getExpensesByCategoryAndMonth(
                @McpToolParam(
                        description = "Expense category: FOOD, TRAVEL or SHOPPING",
                        required = true
                )
                String category,

                @McpToolParam(
                        description = "Expense month in yyyy-MM format",
                        required = true
                )
                String month) {

                logger.info("Get expense by category and month tool invoked | Category : {} | Month : {} ", category, month);        
                return expenseService.getExpensesByCategoryAndMonth(category, month);
        }

        @McpTool(
                name = "summarizeExpensesByCategory",
                description = "Calculate total expenses and category-wise spending "
                        + "for all available expense records."
        )
        public ExpenseMcpResponse<ExpenseSummary> summarizeExpensesByCategory() {
                logger.info("Summarize Expenses By Category tool invoked | Category");
                return expenseService.summarizeExpensesByCategory();
        }
    
        @McpTool(
        name = "getExpensesByPaymentMethod",
        description = "Retrieve expenses filtered by payment method such as UPI, CASH or CARD"
        )
        public List<Expense> getExpensesByPaymentMethod(
                @McpToolParam(description = "Payment method: UPI, CASH or CARD")
                String paymentMethod) {

                logger.info("Get Expenses By Payment Method invoked - | Payment Method: {} ", paymentMethod);
                return expenseService.getExpensesByPaymentMethod(paymentMethod);
        }

        @McpTool(
        name = "getExpensesByUserId",
        description = "Retrieve expenses filtered by paricular user id"
        )
        public String getExpensesByUserId(
                @McpToolParam(description = "User Id details to show the expenses for only that user")
                String userId) {

                logger.info("Get Expenses By user id invoked - | User Id {} ", userId);
                return expenseService.getExpensesByUserId(userId);
        }

}