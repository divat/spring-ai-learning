
package com.dhivakar.ai.config;

import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class RagDatabaseConfig {

    @Bean(defaultCandidate = false)
    @ConfigurationProperties("app.datasource.rag")
    public DataSourceProperties ragDataSourceProperties() {
        //System.getProperty("user.timezone");
        return new DataSourceProperties();
    }

   
    @Bean(name = "ragDataSource", defaultCandidate = false)
    @ConfigurationProperties("app.datasource.rag.configuration")
    public HikariDataSource ragDataSource(
            @Qualifier("ragDataSourceProperties")
            DataSourceProperties properties) {

        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean(name = "ragJdbcTemplate")
    public JdbcTemplate ragJdbcTemplate(
            @Qualifier("ragDataSource") DataSource dataSource) {

        return new JdbcTemplate(dataSource);
    }

    @Bean(name = "ragVectorStore")
    public VectorStore ragVectorStore(
            @Qualifier("ragJdbcTemplate") JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel) {

        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .dimensions(768)
                .distanceType(PgDistanceType.COSINE_DISTANCE)
                .initializeSchema(true)
                .build();
    }

    @Bean(name = "mcpToolVectorStore")
    public VectorStore mcpToolVectorStore(
            @Qualifier("ragJdbcTemplate") JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel) {

        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
                .vectorTableName("mcp_tool_vectors")
                .dimensions(768)
                .distanceType(PgDistanceType.COSINE_DISTANCE)
                .initializeSchema(false)
                .build();
    }
}
