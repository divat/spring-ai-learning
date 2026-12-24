package com.dhivakar.ai.service.intent;

import com.dhivakar.ai.dto.CreateAIResponse;
import com.dhivakar.ai.dto.ExpenseQueryContext;

public interface IntentCapability {

    CreateAIResponse execute(
            String conversationId,
            String message,
            ExpenseQueryContext context
    );
}