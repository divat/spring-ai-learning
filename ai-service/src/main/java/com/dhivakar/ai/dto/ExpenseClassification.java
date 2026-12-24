package com.dhivakar.ai.dto;

import java.math.BigDecimal;

public record ExpenseClassification(
        String merchant,
        BigDecimal amount,
        String category,
        Double confidence,
        String reason
) {
}