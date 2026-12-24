package com.expensetracker.ai.dto;

public record OllamaGenerateOptions(
        Double temperature,
        Integer seed
) {
}