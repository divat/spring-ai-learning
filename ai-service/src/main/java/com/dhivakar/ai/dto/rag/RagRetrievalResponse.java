package com.dhivakar.ai.dto.rag;

import java.util.List;

public record RagRetrievalResponse(
        String question,
        List<RagRetrievedDocument> documents
) {
}