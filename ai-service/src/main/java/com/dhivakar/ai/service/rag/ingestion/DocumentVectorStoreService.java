package com.dhivakar.ai.service.rag.ingestion;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentVectorStoreService {

    private final VectorStore vectorStore;

    public DocumentVectorStoreService(VectorStore ragVectorStore) {
        this.vectorStore = ragVectorStore;
    }

    public void storeChunks(List<Document> chunks) {
        vectorStore.add(chunks);
    }
}