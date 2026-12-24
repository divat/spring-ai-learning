package com.dhivakar.ai.dto.rag;

import java.util.Map;

public record RagRetrievedDocument(
    String id,
    String content,
    Map<String, Object> metadata,
    Double score
) {}
