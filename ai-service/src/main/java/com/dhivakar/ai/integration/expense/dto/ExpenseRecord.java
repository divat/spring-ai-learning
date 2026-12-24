package com.dhivakar.ai.integration.expense.dto;

import java.time.LocalDate;

public record ExpenseRecord(
        String id,
        String userId,
        double amount,
        LocalDate expenseDate,
        String notes,
        LocalDate createdAt,
        String sagaId,
        String categoryCode,
        Long catgId,
        LocalDate updatedAt
) {
}