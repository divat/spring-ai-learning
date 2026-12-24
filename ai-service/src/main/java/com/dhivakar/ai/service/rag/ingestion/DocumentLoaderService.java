package com.dhivakar.ai.service.rag.ingestion;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Service
public class DocumentLoaderService {

    private final ResourcePatternResolver resourceResolver;

    public DocumentLoaderService(
            ResourcePatternResolver resourceResolver) {
        this.resourceResolver = resourceResolver;
    }

    public List<Document> loadDocuments() throws IOException {

        Resource[] resources =
                resourceResolver.getResources("classpath:rag/*.txt");

        return Arrays.stream(resources)
                .flatMap(resource ->
                        new TextReader(resource).read().stream())
                .toList();
    }
}
