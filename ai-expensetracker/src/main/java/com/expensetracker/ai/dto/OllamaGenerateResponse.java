package com.expensetracker.ai.dto;

public record OllamaGenerateResponse(
    String model,
    String response,
    boolean done
) {

}
