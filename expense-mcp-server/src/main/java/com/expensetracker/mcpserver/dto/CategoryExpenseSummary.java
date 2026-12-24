package com.expensetracker.mcpserver.dto;

import java.math.BigDecimal;

public record CategoryExpenseSummary(
        String category,
        BigDecimal total
) {
}
