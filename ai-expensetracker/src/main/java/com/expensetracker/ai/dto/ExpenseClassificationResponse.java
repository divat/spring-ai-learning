package com.expensetracker.ai.dto;

public record ExpenseClassificationResponse (

    String description,
    String category,
    String model

){}
