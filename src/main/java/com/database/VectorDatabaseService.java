package com.database;

import com.config.EnvConfig;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;

import java.util.List;

/**
 * Service for managing vector embeddings in PostgreSQL with pgvector
 */
public class VectorDatabaseService {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    private final DocumentSplitter documentSplitter;

    public VectorDatabaseService() {
        // Initialize pgvector embedding store
        this.embeddingStore = PgVectorEmbeddingStore.builder()
                .host(EnvConfig.getPostgresHost())
                .port(EnvConfig.getPostgresPort())
                .database(EnvConfig.getPostgresDb())
                .user(EnvConfig.getPostgresUser())
                .password(EnvConfig.getPostgresPassword())
                .table("embeddings")
                .dimension(384) // AllMiniLmL6V2 model uses 384 dimensions
                .createTable(true)
                .dropTableFirst(false)
                .build();

        // Initialize embedding model (local, no API needed)
        this.embeddingModel = new AllMiniLmL6V2EmbeddingModel();

        // Initialize document splitter
        this.documentSplitter = DocumentSplitters.recursive(
                500, // max segment size in characters
                50 // overlap between segments
        );
    }

    /**
     * Add a document to the vector database
     */
    public void addDocument(Document document) {
        // Split document into segments
        List<TextSegment> segments = documentSplitter.split(document);

        // Generate embeddings for each segment
        for (TextSegment segment : segments) {
            Embedding embedding = embeddingModel.embed(segment).content();
            embeddingStore.add(embedding, segment);
        }

        System.out.println("Added " + segments.size() + " segments to vector database");
    }

    /**
     * Search for similar text segments
     */
    public List<EmbeddingMatch<TextSegment>> search(String query, int maxResults) {
        // Generate embedding for the query
        Embedding queryEmbedding = embeddingModel.embed(query).content();

        // Search for similar embeddings
        return embeddingStore.findRelevant(queryEmbedding, maxResults);
    }

    /**
     * Search with a minimum relevance score
     */
    public List<EmbeddingMatch<TextSegment>> search(String query, int maxResults, double minScore) {
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        return embeddingStore.findRelevant(queryEmbedding, maxResults, minScore);
    }

    /**
     * Get the embedding store (for advanced usage)
     */
    public EmbeddingStore<TextSegment> getEmbeddingStore() {
        return embeddingStore;
    }

    /**
     * Get the embedding model (for advanced usage)
     */
    public EmbeddingModel getEmbeddingModel() {
        return embeddingModel;
    }
}
