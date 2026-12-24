
package com.dhivakar.ai.dto;

public record CreateAIConversationResponse(
        String conversationId,
        String userId,
        String clientService
) {
}
