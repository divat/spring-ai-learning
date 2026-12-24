package com.dhivakar.ai.dto.rag;

import java.util.List;

public record RagQueryResponse(
        String question,
        String answer,
        List<RagRetrievedDocument> sources
) {
}