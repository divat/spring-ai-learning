package com.dhivakar.ai.service.rag.ingestion;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

//No need of injection in orchestrator. Ollama loads the embbeding model
@Service
public class DocumentEmbeddingService {

    private final EmbeddingModel embeddingModel;

    public DocumentEmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public List<float[]> generateEmbeddings(List<Document> chunks) {

        return chunks.stream()
                .map(chunk -> embeddingModel.embed(chunk.getText()))
                .toList();
    }

}
