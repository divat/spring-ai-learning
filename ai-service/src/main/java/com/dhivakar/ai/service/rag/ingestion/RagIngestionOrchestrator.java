
package com.dhivakar.ai.service.rag.ingestion;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class RagIngestionOrchestrator {

    private final DocumentLoaderService documentLoaderService;
    private final DocumentChunkingService documentChunkingService;
    private final DocumentVectorStoreService documentVectorStoreService;

    public RagIngestionOrchestrator(
            DocumentLoaderService documentLoaderService,
            DocumentChunkingService documentChunkingService,
            DocumentVectorStoreService documentVectorStoreService) {

        this.documentLoaderService = documentLoaderService;
        this.documentChunkingService = documentChunkingService;
        this.documentVectorStoreService = documentVectorStoreService;
    }

    public void ingest() throws IOException {

        // Step 1: Load source documents
        List<Document> documents =
                documentLoaderService.loadDocuments();

        // Step 2: Split documents into chunks
        List<Document> chunks =
                documentChunkingService.chunkDocuments(documents);

        // Step 3: Generate embeddings and persist through PgVectorStore
        documentVectorStoreService.storeChunks(chunks);
    }
}
