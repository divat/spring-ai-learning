package com.dhivakar.ai.service.mcp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class McpToolVectorStoreService {

    private static final Logger log =
            LoggerFactory.getLogger(McpToolVectorStoreService.class);

    private static final String TOOL_TYPE = "MCP_TOOL";

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    public McpToolVectorStoreService(
            @Qualifier("mcpToolVectorStore") VectorStore vectorStore,
            JdbcTemplate jdbcTemplate) {

        this.vectorStore = vectorStore;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void reconcileTools(
            String serverName,
            ToolCallback[] callbacks) {

        Map<String, ExistingTool> existingTools =
                loadExistingTools(serverName);

        Set<String> discoveredToolNames = Arrays.stream(callbacks)
                .map(callback -> callback.getToolDefinition().name())
                .collect(Collectors.toSet());

        int inserted = 0;
        int updated = 0;
        int reactivated = 0;
        int unchanged = 0;
        int removed = 0;

        for (ToolCallback callback : callbacks) {

            ToolDefinition definition = callback.getToolDefinition();

            String toolName = definition.name();
            String description = definition.description();
            String inputSchema = definition.inputSchema();

            String definitionHash = calculateDefinitionHash(
                    toolName,
                    description,
                    inputSchema
            );

            ExistingTool existing = existingTools.get(toolName);

            // New tool
            if (existing == null) {

                saveTool(serverName, toolName, description,
                        inputSchema, definitionHash);

                inserted++;
                continue;
            }

            // Existing tool, definition unchanged
            if (existing.definitionHash() != null
                    && existing.definitionHash().equals(definitionHash)) {

                if (!existing.active()) {
                    reactivateTool(serverName, toolName);
                    reactivated++;
                }
                else {
                    unchanged++;
                }

                continue;
            }

            // Existing tool, definition modified
            saveTool(serverName, toolName, description,
                    inputSchema, definitionHash);

            updated++;
        }

        // Identify tools no longer exposed by this server
        for (String existingToolName : existingTools.keySet()) {

            if (!discoveredToolNames.contains(existingToolName)
                    && existingTools.get(existingToolName).active()) {

                deactivateTool(serverName, existingToolName);
                removed++;
            }
        }

        log.info(
                "MCP tool reconciliation completed for server {}: "
                + "inserted={}, updated={}, reactivated={}, "
                + "unchanged={}, removed={}",
                serverName, inserted, updated, reactivated,
                unchanged, removed
        );
    }

    private Map<String, ExistingTool> loadExistingTools(
            String serverName) {

        return jdbcTemplate.query(
                """
                SELECT
                    metadata ->> 'toolName' AS tool_name,
                    metadata ->> 'definitionHash' AS definition_hash,
                    COALESCE((metadata ->> 'active')::boolean, false) AS active
                FROM mcp_tool_vectors
                WHERE metadata ->> 'serverName' = ?
                  AND metadata ->> 'type' = ?
                """,
                (rs, rowNum) -> new ExistingTool(
                        rs.getString("tool_name"),
                        rs.getString("definition_hash"),
                        rs.getBoolean("active")
                ),
                serverName,
                TOOL_TYPE
        ).stream().collect(Collectors.toMap(
                ExistingTool::toolName,
                Function.identity()
        ));
    }

    private void saveTool(
            String serverName,
            String toolName,
            String description,
            String inputSchema,
            String definitionHash) {

        String documentId = generateDocumentId(serverName, toolName);

        String embeddingText = """
                Tool Name: %s

                Description: %s

                Input Schema: %s
                """.formatted(toolName, description, inputSchema);

        Document document = new Document(
                documentId,
                embeddingText,
                Map.of(
                        "type", TOOL_TYPE,
                        "serverName", serverName,
                        "toolName", toolName,
                        "description", description,
                        "inputSchema", inputSchema,
                        "definitionHash", definitionHash,
                        "active", true
                )
        );

        // PgVectorStore writes the document using its stable ID.
        // No explicit delete is required.
        vectorStore.add(List.of(document));
    }

    private void reactivateTool(
            String serverName,
            String toolName) {

        String documentId = generateDocumentId(serverName, toolName);

        jdbcTemplate.update(
                """
                UPDATE mcp_tool_vectors
                SET metadata =
                    jsonb_set(metadata::jsonb, '{active}', 'true'::jsonb)::json
                WHERE id = ?
                """,
                UUID.fromString(documentId)
        );
    }

    private void deactivateTool(
            String serverName,
            String toolName) {

        String documentId = generateDocumentId(serverName, toolName);

        jdbcTemplate.update(
                """
                UPDATE mcp_tool_vectors
                SET metadata =
                    jsonb_set(metadata::jsonb, '{active}', 'false'::jsonb)::json
                WHERE id = ?
                """,
                UUID.fromString(documentId)
        );
    }

    private String generateDocumentId(
            String serverName,
            String toolName) {

        return UUID.nameUUIDFromBytes(
                (serverName + "::" + toolName)
                        .getBytes(StandardCharsets.UTF_8)
        ).toString();
    }

    private String calculateDefinitionHash(
            String toolName,
            String description,
            String inputSchema) {

        String definition = String.join(
                "::",
                toolName,
                description == null ? "" : description,
                inputSchema == null ? "" : inputSchema
        );

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                    digest.digest(definition.getBytes(StandardCharsets.UTF_8))
            );
        }
        catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", exception
            );
        }
    }

    public List<Document> searchTools(String question, int topK) {

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(topK)
                .similarityThreshold(0.0)
                .filterExpression(
                        "type == 'MCP_TOOL' && active == true"
                )
                .build();

        return vectorStore.similaritySearch(searchRequest);
    }

    private record ExistingTool(
            String toolName,
            String definitionHash,
            boolean active) {
    }
}