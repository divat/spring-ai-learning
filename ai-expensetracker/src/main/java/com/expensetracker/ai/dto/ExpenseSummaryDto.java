package com.expensetracker.ai.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ExpenseSummaryDto(

    @NotBlank(message = "Description cannot be blank")
    String description,

    @NotNull(message = "Amount cannot be null")
    @DecimalMin(value = "0.01", message = "Amount must be positive")
    BigDecimal amount,

    @NotBlank(message = "Category cannot be blank")
    String category,

    @NotNull(message = "Date cannot be null")
    LocalDate date

) {}
