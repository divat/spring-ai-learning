package com.expensetracker.mcpserver.service;


import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.expensetracker.mcpserver.client.ExpenseServiceClient;
import com.expensetracker.mcpserver.dto.CategoryExpenseSummary;
import com.expensetracker.mcpserver.dto.ExpenseMcpResponse;
import com.expensetracker.mcpserver.dto.ExpenseResponse;
import com.expensetracker.mcpserver.dto.ExpenseSummary;
import com.expensetracker.mcpserver.exception.InvalidExpenseRequestException;
import com.expensetracker.mcpserver.model.Expense;
import com.expensetracker.mcpserver.repository.ExpenseRepository;

@Service
public class ExpenseMCPService {

    private static final Logger logger = LoggerFactory.getLogger(ExpenseMCPService.class);

    private static final Set<String> VALID_CATEGORIES =
            Set.of("FOOD", "TRAVEL", "SHOPPING");

    private final ExpenseRepository expenseRepository;
    //private final ExpenseServiceClient expenseServiceClient;

    public  ExpenseMCPService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public ExpenseMcpResponse<List<Expense>> getExpenseByCategory(String category) {
        logger.atInfo().setMessage("Get expense by category").addKeyValue("category", category).log();
        
        String normalizedCategory = normalizeCategory(category);

        if(!VALID_CATEGORIES.contains(normalizedCategory)){
            logger.atWarn().setMessage("Invalid category").addKeyValue("category", normalizedCategory).log();
            return ExpenseMcpResponse.failure(
                    "INVALID_CATEGORY",
                    "The category '" + category + "' is not supported."
            );
        }

        List<Expense> expenses = expenseRepository.findAll()
                .values()
                .stream()
                .filter(expense -> expense.category().equals(normalizedCategory))
                .toList();

        if(expenses.isEmpty()) {
            logger.atWarn().setMessage("No expenses found for this category")
                        .addKeyValue("category", normalizedCategory).log();
             return ExpenseMcpResponse.failure(
                    "NO_EXPENSES_FOUND",
                    "No expenses found for category " + normalizedCategory
            );
        }

        return ExpenseMcpResponse.success(expenses);

    }

     public ExpenseMcpResponse<List<Expense>>
                getExpensesByCategoryAndMonth(String category, String month) {

        String normalizedCategory = normalizeCategory(category);

        if (!VALID_CATEGORIES.contains(normalizedCategory)) {
            return ExpenseMcpResponse.failure(
                    "INVALID_CATEGORY",
                    "The category '" + category + "' is not supported."
            );
        }

        YearMonth yearMonth;

        try {
            yearMonth = YearMonth.parse(month);
        } catch (DateTimeParseException | NullPointerException exception) {
            return ExpenseMcpResponse.failure(
                    "INVALID_MONTH",
                    "Month must be in yyyy-MM format, for example 2026-12."
            );
        }

        List<Expense> result = expenseRepository.findAll()
                .values()
                .stream()
                .filter(expense ->
                        expense.category().equals(normalizedCategory))
                .filter(expense ->
                        YearMonth.from(expense.expenseDate())
                                .equals(yearMonth))
                .toList();

        if (result.isEmpty()) {
            return ExpenseMcpResponse.failure(
                    "NO_EXPENSES_FOUND",
                    "No expenses found for category " + normalizedCategory
                            + " in " + month
            );
        }

        return ExpenseMcpResponse.success(result);
    }

    public ExpenseMcpResponse<ExpenseSummary> summarizeExpensesByCategory() {

        Map<String, BigDecimal> categoryTotals =
                expenseRepository.findAll()
                        .values()
                        .stream()
                        .collect(Collectors.groupingBy(
                                Expense::category,
                                Collectors.reducing(
                                        BigDecimal.ZERO,
                                        Expense::amount,
                                        BigDecimal::add
                                )
                        ));

        if (categoryTotals.isEmpty()) {
            return ExpenseMcpResponse.failure(
                    "NO_EXPENSE_DATA",
                    "No expense data is available for summarization."
            );
        }

        List<CategoryExpenseSummary> categorySummary =
                categoryTotals.entrySet()
                        .stream()
                        .map(entry -> new CategoryExpenseSummary(
                                entry.getKey(),
                                entry.getValue()
                        ))
                        .toList();

        BigDecimal totalExpense = categoryTotals.values()
                .stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ExpenseSummary summary = new ExpenseSummary(
                totalExpense,
                "INR",
                categorySummary
        );

        return ExpenseMcpResponse.success(summary);
    }

    public List<Expense> getExpensesByPaymentMethod(String paymentMethod) {

        if (paymentMethod == null || paymentMethod.isBlank()) {
                throw new IllegalArgumentException("Payment method is required");
        }

        List<Expense> expenses =
                expenseRepository.findByPaymentMethod(paymentMethod);

        if (expenses.isEmpty()) {
                throw new IllegalArgumentException(
                        "No expenses found for payment method: " + paymentMethod);
        }

        return expenses;
    }

    public String getExpensesByUserId(String userId) {

        return "Implementation is in progress to provide the expenses based on the user details.";
    }

    private String normalizeCategory(String category) {
        return category == null ? "" : category.trim().toUpperCase();
    } 
    

}
