package com.dhivakar.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.dhivakar.ai.service.rag.ingestion.DocumentChunkingService;
import com.dhivakar.ai.service.rag.ingestion.DocumentEmbeddingService;
import com.dhivakar.ai.service.rag.ingestion.DocumentLoaderService;

@SpringBootTest
public class DocumentLoaderServiceTest {

    @Autowired
    private DocumentLoaderService documentLoaderService;

    @Autowired
    private DocumentChunkingService documentChunkingService;

    @Autowired
    private DocumentEmbeddingService embeddingService;

    @Test
    void shouldLoadDocuments() throws IOException {

        List<Document> documents = documentLoaderService.loadDocuments();

        System.out.println("Total documents: " + documents.size());

        for (Document document : documents) {
            System.out.println("Document ID: " + document.getId());
            System.out.println("Metadata: " + document.getMetadata());
            System.out.println("Content: " + document.getText());
        }

        assertEquals(3, documents.size());
    }

    @Test
    void shouldChunkDocuments() throws IOException {

        List<Document> documents = documentLoaderService.loadDocuments();

        List<Document> chunks =
                documentChunkingService.chunkDocuments(documents);

        System.out.println("Original documents: " + documents.size());
        System.out.println("Generated chunks: " + chunks.size());

        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);

            System.out.println("\nChunk: " + (i + 1));
            System.out.println("ID: " + chunk.getId());
            System.out.println("Metadata: " + chunk.getMetadata());
            System.out.println("Content: " + chunk.getText());
        }

        assertFalse(chunks.isEmpty());
    }

    @Test
    void shouldGenerateEmbeddings() throws IOException {

        List<Document> documents = documentLoaderService.loadDocuments();

        List<Document> chunks =
                documentChunkingService.chunkDocuments(documents);

        List<float[]> embeddings =
                embeddingService.generateEmbeddings(chunks);

        System.out.println("Total chunks: " + chunks.size());
        System.out.println("Total embeddings: " + embeddings.size());

        for (float[] embedding : embeddings) {
            System.out.println("Embedding dimensions: " + embedding.length);
        }

        assertEquals(chunks.size(), embeddings.size());
    }
}
