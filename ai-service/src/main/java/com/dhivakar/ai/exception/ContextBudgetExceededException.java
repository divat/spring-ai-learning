package com.dhivakar.ai.exception;

public class ContextBudgetExceededException extends RuntimeException {

    public ContextBudgetExceededException(
            int inputTokenCount,
            int availableInputBudget) {

        super("Prompt exceeds available context budget. "
                + "Input tokens: " + inputTokenCount
                + ", Available budget: " + availableInputBudget);
    }
}
