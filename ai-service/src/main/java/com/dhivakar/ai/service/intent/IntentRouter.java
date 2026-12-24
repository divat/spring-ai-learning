package com.dhivakar.ai.service.intent;

import org.springframework.stereotype.Component;

import com.dhivakar.ai.dto.AIIntent;
import com.dhivakar.ai.service.capability.expense.ExpenseQueryIntentService;
import com.dhivakar.ai.service.capability.summarization.ExpenseSummarizationIntentService;

@Component
public class IntentRouter {

    private final ExpenseQueryIntentService expenseQueryIntentService;
    private final ExpenseSummarizationIntentService summarizationIntentService;

     public IntentRouter(ExpenseQueryIntentService expenseQueryIntentService,
                    ExpenseSummarizationIntentService summarizationIntentService) {
        this.expenseQueryIntentService = expenseQueryIntentService;
        this.summarizationIntentService = summarizationIntentService;
    }

    public IntentCapability  route(AIIntent intent) {

        return switch (intent) {
            case EXPENSE_QUERY -> 
                    expenseQueryIntentService;
            case EXPENSE_SUMMARIZATION -> 
                 summarizationIntentService;
            default -> 
                throw new IllegalArgumentException("No capability implemented for intent: " +intent);
        };
    }

}
