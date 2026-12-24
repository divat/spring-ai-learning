package com.dhivakar.ai.service.rag.service;

import java.util.List;
import java.util.stream.Collectors;

import com.dhivakar.ai.dto.rag.RagRetrievedDocument;
import org.springframework.stereotype.Component;

@Component
public class RagContextBuilder {

    public String buildContext(
            List<RagRetrievedDocument> documents) {

        if (documents == null || documents.isEmpty()) {
            return "";
        }

        return documents.stream()
                .map(document -> """
                        Source: %s

                        Content:
                        %s
                        """.formatted(
                        document.metadata().get("source"),
                        document.content()
                ))
                .collect(Collectors.joining("\n---\n"));
    }
}
