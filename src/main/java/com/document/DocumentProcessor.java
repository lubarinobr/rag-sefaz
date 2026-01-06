package com.document;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentParser;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import lombok.extern.slf4j.Slf4j;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;

/**
 * Service for processing PDF documents
 */
@Slf4j
public class DocumentProcessor {

    private final DocumentParser pdfParser;

    public DocumentProcessor() {
        this.pdfParser = new ApachePdfBoxDocumentParser();
    }

    /**
     * Load a PDF document from a file path
     */
    public Document loadPdf(String filePath) throws IOException {
        return loadPdf(Path.of(filePath));
    }

    /**
     * Load a PDF document from a Path
     */
    public Document loadPdf(Path filePath) throws IOException {
        log.info("Loading PDF: {}", filePath);

        try (InputStream inputStream = new FileInputStream(filePath.toFile())) {
            Document document = pdfParser.parse(inputStream);
            log.info("Successfully loaded PDF with {} characters", document.text().length());
            return document;
        }
    }

    /**
     * Load a PDF from an InputStream
     */
    public Document loadPdf(InputStream inputStream) {
        log.info("Loading PDF from InputStream");
        Document document = pdfParser.parse(inputStream);
        log.info("Successfully loaded PDF with {} characters", document.text().length());
        return document;
    }
}
