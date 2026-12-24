# AI Engineering with Spring AI

## Overview

This project represents my hands-on learning journey in building AI-powered applications using Java, Spring Boot, and modern AI integration frameworks.

The focus is on LLM integration, tokenization, context window management, embeddings, RAG, and Model Context Protocol (MCP), with an emphasis on practical implementation and enterprise AI architecture.

## Technology Stack

- **Java & Spring Boot** – AI service development and REST API integration
- **Spring AI** – LLM integration, prompt management, chat interactions, tool calling, and MCP client integration
- **Ollama** – Local LLM and embedding model runtime
- **Qwen** – Local LLM for text generation and reasoning
- **DJL** – Tokenizer library for token counting and context window management
- **nomic-embed-text** – Embedding model for generating vector representations of text
- **PostgreSQL & pgvector** – Vector storage and similarity search
- **MCP (Model Context Protocol)** – Standardized integration between AI applications and external tools

## Key Learnings & Implementations

### LLM Integration
- Integrated locally hosted Qwen models with Spring AI using Ollama.
- Implemented prompt-based LLM interactions through application APIs.
- Explored prompt construction, model configuration, and context management.

### Tokenization & Context Window Management
- Explored tokenization using DJL tokenizer libraries.
- Implemented token counting to understand and manage LLM context window limitations.
- Learned how token usage affects prompt size, conversation history, and model requests.

### Embeddings & Vector Search
- Integrated the `nomic-embed-text` embedding model through Ollama.
- Generated vector representations of text for semantic retrieval.
- Configured PostgreSQL with pgvector for embedding storage and similarity search.

### Retrieval-Augmented Generation (RAG)
- Implemented document ingestion, chunking, embedding generation, and vector storage.
- Built semantic retrieval APIs to find relevant document chunks based on user queries.
- Integrated retrieved context into LLM prompts to generate context-aware responses with source references.

### Model Context Protocol (MCP)
- Explored MCP architecture, including clients, servers, tool discovery, and tool execution.
- Integrated GitHub MCP using Spring AI MCP client capabilities.
- Implemented dynamic tool discovery and synchronization.
- Learned how MCP enables AI applications to interact with external capabilities through standardized tool interfaces.

### Spring AI MCP & Tool Integration
- Integrated MCP-discovered tools into Spring AI LLM interactions.
- Explored LLM-driven tool selection, application-side tool execution, and result handling.
- Studied semantic tool retrieval and vector-based tool registries to identify relevant tools and reduce unnecessary LLM calls.

## Architecture Goal

Build a reusable, independently deployable AI microservice that exposes AI capabilities to multiple business microservices through REST APIs and standardized tool integrations.

The AI service supports LLM interactions, embeddings, RAG, and MCP-based tool execution while keeping business logic and authoritative business data within their respective domain services.

## Learning Objective

Develop practical expertise in integrating LLMs into enterprise Java applications, building AI-enabled backend services, implementing RAG pipelines, and designing extensible AI architectures using Spring AI and MCP.
