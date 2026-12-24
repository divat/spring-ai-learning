package com.expensetracker.ai.dto;

public record OllamaGenerateRequest(
    String model,
    String prompt,
    boolean stream,
    OllamaGenerateOptions options
) {

}
