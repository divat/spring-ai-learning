package com.dhivakar.ai.dto;

import java.util.List;

public record IntentIdentificationResponse(
    IntentIdentificationStatus status,
    List<IdentifiedIntent> intents,
    String clarificationQuestion,
    ExpenseQueryContext parameters,
    String resolvedRequest
) {

}
