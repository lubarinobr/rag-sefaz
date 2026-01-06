package com.service;

/**
 * Service interface for Retrieval-Augmented Generation (RAG) operations.
 */
public interface RagService {

    /**
     * Ask a question to the RAG system.
     * The system will try to answer from Semantic Cache first, then fallback to
     * RAG.
     * 
     * @param question The user's question.
     * @return The generated or cached answer.
     */
    String ask(String question);

    /**
     * Index a document (e.g., PDF) into the vector database.
     * 
     * @param documentPath Absolute or relative path to the document.
     */
    void indexDocument(String documentPath);
}
