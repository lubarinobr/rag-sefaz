package com.database;

import com.config.EnvConfig;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Service to handle Semantic Caching of Q&A pairs.
 * 
 * Stores questions and their answers.
 * When a new question comes in, checks if a semantically similar question
 * exists.
 */
@Slf4j
public class SemanticCacheService {

    private final EmbeddingStore<TextSegment> cacheStore;
    private static final String CACHE_TABLE = "semantic_cache";
    private static final double SIMILARITY_THRESHOLD = 0.85; // Lowered to allow better semantic matching

    public SemanticCacheService() {
        this.cacheStore = PgVectorEmbeddingStore.builder()
                .host(EnvConfig.getPostgresHost())
                .port(EnvConfig.getPostgresPort())
                .database(EnvConfig.getPostgresDb())
                .user(EnvConfig.getPostgresUser())
                .password(EnvConfig.getPostgresPassword())
                .table(CACHE_TABLE)
                .dimension(384) // Same functionality as main DB
                .createTable(true)
                .dropTableFirst(false)
                .build();
    }

    /**
     * Try to retrieve a cached answer for the given question embedding.
     * 
     * @param questionEmbedding The embedding of the user's question
     * @return The cached answer string, or null if no cache hit.
     */
    public String getCachedAnswer(Embedding questionEmbedding) {
        log.info("Checking semantic cache...");

        // Find relevant segments (questions) that match the embedding
        // We only need the top 1 most similar question
        List<EmbeddingMatch<TextSegment>> matches = cacheStore.findRelevant(questionEmbedding, 1, SIMILARITY_THRESHOLD);

        if (!matches.isEmpty()) {
            EmbeddingMatch<TextSegment> bestMatch = matches.get(0);
            log.info("Cache HIT! Found similar question (Score: {:.4f}): \"{}\"",
                    bestMatch.score(), bestMatch.embedded().text());

            // The "TextSegment" stored is the Question.
            // The Answer is stored in the metadata.
            return bestMatch.embedded().metadata("answer");
        }

        log.info("Cache MISS");
        return null;
    }

    /**
     * Store a new Q&A pair in the cache.
     * 
     * @param question          The user's question text
     * @param questionEmbedding The embedding of the question
     * @param answer            The generated answer
     */
    public void cacheAnswer(String question, Embedding questionEmbedding, String answer) {
        log.info("Caching answer for future use...");

        // Store the QUESTION as the text segment, so we can search against it.
        // Store the ANSWER in the metadata so we can retrieve it.
        TextSegment segment = TextSegment.from(question);
        segment.metadata().add("answer", answer);
        segment.metadata().add("cached_at", String.valueOf(System.currentTimeMillis()));

        cacheStore.add(questionEmbedding, segment);
        log.info("Saved to semantic cache.");
    }
}
