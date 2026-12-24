
package com.dhivakar.ai.dto;

public record CreateAIRequest(
        String userId,
        String clientService,
        String message
) {
}
