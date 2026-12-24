package com.dhivakar.ai.controller.rag;

import com.dhivakar.ai.service.rag.ingestion.RagIngestionOrchestrator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class RagIngestionController {

    private final RagIngestionOrchestrator ingestionOrchestrator;

    public RagIngestionController(
            RagIngestionOrchestrator ingestionOrchestrator) {
        this.ingestionOrchestrator = ingestionOrchestrator;
    }

    @PostMapping("/ingest")
    public ResponseEntity<Map<String, String>> ingest() throws IOException {

        ingestionOrchestrator.ingest();

        return ResponseEntity.ok(
                Map.of("message", "RAG document ingestion completed successfully")
        );
    }
}
