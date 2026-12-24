package com.dhivakar.ai.dto;

public record ExpenseQueryContext(
        String category,
        String month,
        String year,
        boolean comparisonRequired,
        String comparisonMonth
) {
}
