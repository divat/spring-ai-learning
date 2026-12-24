package com.dhivakar.ai.service.rag.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.dhivakar.ai.dto.rag.RagQueryResponse;
import com.dhivakar.ai.dto.rag.RagRetrievedDocument;

@Service
public class RagQueryService {

    private final RagRetrievalService retrievalService;
    private final RagContextBuilder contextBuilder;
    private final RagGenerationService generationService;

    public RagQueryService(
            RagRetrievalService retrievalService,
            RagContextBuilder contextBuilder,
            RagGenerationService generationService) {

        this.retrievalService = retrievalService;
        this.contextBuilder = contextBuilder;
        this.generationService = generationService;
    }

    public RagQueryResponse query(String question) {

        // 1. Retrieve relevant documents
        List<RagRetrievedDocument> documents =
                retrievalService.retrieve(question);

        // 2. Build context
        String context =
                contextBuilder.buildContext(documents);

        // 3. Generate answer using Qwen
        String answer =
                generationService.generate(question, context);

        // 4. Return answer and retrieved sources
        return new RagQueryResponse(
                question,
                answer,
                documents
        );
    }
}