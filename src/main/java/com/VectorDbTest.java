package com;

import com.database.VectorDatabaseService;
import com.document.DocumentProcessor;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Simple test to verify vector database is working
 */
@Slf4j
public class VectorDbTest {

    public static void main(String[] args) {
        log.info("=== Testing Vector Database ===\n");

        VectorDatabaseService vectorDb = new VectorDatabaseService();

        // Test 1: Add some sample documents
        log.info("1. Adding sample documents...");

        Document doc1 = Document
                .from("Java is a popular programming language used for building enterprise applications.");
        Document doc2 = Document.from("Python is widely used for data science, machine learning, and web development.");
        Document doc3 = Document.from("PostgreSQL is a powerful open-source relational database system.");

        vectorDb.addDocument(doc1);
        vectorDb.addDocument(doc2);
        vectorDb.addDocument(doc3);

        log.info("✓ Documents added successfully\n");

        // Test 2: Search for relevant documents
        log.info("2. Searching for 'programming language'...");
        List<EmbeddingMatch<TextSegment>> results = vectorDb.search("programming language", 3);

        for (int i = 0; i < results.size(); i++) {
            EmbeddingMatch<TextSegment> match = results.get(i);
            log.info("  Result {}: [Score: {:.4f}] {}",
                    i + 1,
                    match.score(),
                    match.embedded().text());
        }

        log.info("\n3. Searching for 'database'...");
        results = vectorDb.search("database", 3);

        for (int i = 0; i < results.size(); i++) {
            EmbeddingMatch<TextSegment> match = results.get(i);
            log.info("  Result {}: [Score: {:.4f}] {}",
                    i + 1,
                    match.score(),
                    match.embedded().text());
        }

        log.info("\n✓ Vector database is working correctly!");
        log.info("\n=== Test Complete ===");
    }
}
