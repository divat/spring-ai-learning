package com.expensetracker.mcpserver.dto;

import java.math.BigDecimal;

public record ExpenseResponse(
        Long expenseId,
        String description,
        BigDecimal amount,
        String category,
        String status
) {
}