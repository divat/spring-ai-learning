package com.dhivakar.ai.dto.rag;

import jakarta.validation.constraints.NotBlank;

public record RagRetrievalRequest(
   
    @NotBlank(message = "Question must not be empty")
    String question
    
) {
}
