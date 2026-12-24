package com.expensetracker.mcpserver.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Expense(
    Long id,
    String description,
    String category,
    BigDecimal amount,
    String currency,
    LocalDate expenseDate,
    String paymentMethod
) {}
