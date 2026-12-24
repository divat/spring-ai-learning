package com.dhivakar.ai.integration.expense.dto;

import java.util.List;

public record ExpenseSearchResponse(
        List<ExpenseRecord> data,
        Object error,
        boolean success
) {
}