package com.expensetracker.ai.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;

public record ExpenseClassificationRequest (

    @NotBlank(message = "Expense description is required")
    String description,

    List<@NotBlank String> allowedCategories

){}
