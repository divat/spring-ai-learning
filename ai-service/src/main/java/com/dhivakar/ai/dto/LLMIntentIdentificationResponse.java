package com.dhivakar.ai.dto;

import java.util.List;

public record LLMIntentIdentificationResponse(
        String status,
        List<LLMIdentifiedIntent> intents,
        String clarificationQuestion,
        ExpenseQueryContext parameters,
        String resolvedRequest
) {
}