package com.dhivakar.ai.service.context;

public record ContextAnalysis(
    
    int inputTokenCount,
    int availableInputBudget,
    boolean withinBudget

) {}
