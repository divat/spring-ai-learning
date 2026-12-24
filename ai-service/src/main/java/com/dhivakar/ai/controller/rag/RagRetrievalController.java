package com.dhivakar.ai.controller.rag;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dhivakar.ai.dto.rag.RagQueryResponse;
import com.dhivakar.ai.dto.rag.RagRetrievalRequest;
import com.dhivakar.ai.dto.rag.RagRetrievalResponse;
import com.dhivakar.ai.dto.rag.RagRetrievedDocument;
import com.dhivakar.ai.service.rag.service.RagQueryService;
import com.dhivakar.ai.service.rag.service.RagRetrievalService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rag")
public class RagRetrievalController {

    private final RagRetrievalService ragRetrievalService;

    private final RagQueryService queryService;

    public RagRetrievalController(RagRetrievalService ragRetrievalService,
                    RagQueryService queryService
    ) {
        this.ragRetrievalService = ragRetrievalService;
        this.queryService = queryService;
    }

    @PostMapping("/retrieve")
    public ResponseEntity<RagRetrievalResponse> retrieve(@Valid @RequestBody RagRetrievalRequest request) {

        List<RagRetrievedDocument> documents = ragRetrievalService.retrieve(request.question());

        return ResponseEntity.ok(
                new RagRetrievalResponse(
                    request.question(), 
                    documents
                )  
        );

    }

    @PostMapping("/query")
    public ResponseEntity<RagQueryResponse> query(
            @Valid @RequestBody String request) {

        return ResponseEntity.ok(
                queryService.query(request)
        );
    }

}
