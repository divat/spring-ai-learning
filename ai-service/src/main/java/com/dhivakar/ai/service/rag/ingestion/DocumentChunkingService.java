
package com.dhivakar.ai.service.rag.ingestion;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentChunkingService {

    private final TokenTextSplitter textSplitter;

    public DocumentChunkingService() {
        this.textSplitter = TokenTextSplitter.builder()
                .withChunkSize(300)
                .withMinChunkSizeChars(50)
                .withMinChunkLengthToEmbed(10)
                .withKeepSeparator(true)
                .build();
    }

    public List<Document> chunkDocuments(List<Document> documents) {
        return textSplitter.apply(documents);
    }

    
}
