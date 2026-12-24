package com.expensetracker.mcpserver.dto;

import java.math.BigDecimal;
import java.util.List;

public record ExpenseSummary(
        BigDecimal totalExpense,
        String currency,
        List<CategoryExpenseSummary> categorySummary
) {
}
