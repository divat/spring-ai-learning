package com.dhivakar.ai.service.rag.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.dhivakar.ai.dto.rag.RagRetrievedDocument;

@Service
public class RagRetrievalService {

    private static final Logger log = LoggerFactory.getLogger(RagRetrievalService.class);

    private final VectorStore vectorStore;

    public RagRetrievalService(@Qualifier("ragVectorStore")VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public List<RagRetrievedDocument> retrieve(String question) {
       log.info("Retrieving documents for user question - {}", question);
       log.atInfo().setMessage("Retrieve documents from vector store").addKeyValue("LLMQuestion", question).log();
    
       SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(5)
                .similarityThreshold(0.7)
                .build();

       log.info("Converted user request into vector - {}", searchRequest);

       List<Document> documents = vectorStore.similaritySearch(searchRequest);

       return documents.stream()
            .map(document -> new RagRetrievedDocument(
                    document.getId(), 
                    document.getText(), 
                    document.getMetadata(),
                    document.getScore()
                ))
             .toList();


    }

}
