package com.service;

import com.config.EnvConfig;
import com.database.SemanticCacheService;
import com.document.DocumentProcessor;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel; // Import OpenAI Model
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Implementation of RagService using Semantic Cache, Hybrid Search, and Global
 * URL Discovery.
 */
@Slf4j
public class RagServiceImpl implements RagService {

    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModel;
    private final DocumentSplitter documentSplitter;
    private final DocumentProcessor documentProcessor;
    private final ChatLanguageModel chatModel;
    private final SemanticCacheService semanticCache;

    private final List<TextSegment> allSegments = new ArrayList<>();
    private final Set<String> globalDetectedUrls = new HashSet<>();

    public RagServiceImpl() {
        // Initialize Vector Store
        this.embeddingStore = PgVectorEmbeddingStore.builder()
                .host(EnvConfig.getPostgresHost())
                .port(EnvConfig.getPostgresPort())
                .database(EnvConfig.getPostgresDb())
                .user(EnvConfig.getPostgresUser())
                .password(EnvConfig.getPostgresPassword())
                .table("embeddings_rag_v2")
                .dimension(384)
                .createTable(true)
                .dropTableFirst(false)
                .build();

        this.embeddingModel = new AllMiniLmL6V2EmbeddingModel();
        this.semanticCache = new SemanticCacheService();
        this.documentSplitter = DocumentSplitters.recursive(800, 200);
        this.documentProcessor = new DocumentProcessor();

        // Initialize Chat Model based on Provider
        String provider = EnvConfig.getLlmProvider().toLowerCase();
        log.info("Initializing LLM Provider: {}", provider);

        if ("openai".equals(provider)) {
            this.chatModel = OpenAiChatModel.builder()
                    .apiKey(EnvConfig.getOpenAiApiKey())
                    .modelName(EnvConfig.getOpenAiModelName())
                    .temperature(0.2)
                    .timeout(Duration.ofMinutes(2))
                    .build();
        } else {
            // Default to Gemini
            this.chatModel = GoogleAiGeminiChatModel.builder()
                    .apiKey(EnvConfig.getGoogleAiApiKey())
                    .modelName(EnvConfig.getGeminiModelName())
                    .temperature(0.2)
                    .maxOutputTokens(8192)
                    .timeout(Duration.ofMinutes(2))
                    .build();
        }
    }

    @Override
    public void indexDocument(String documentPath) {
        try {
            log.info("=== Indexing PDF: {} ===", documentPath);
            Document document = documentProcessor.loadPdf(documentPath);

            extractGlobalUrls(document.text());

            List<TextSegment> segments = documentSplitter.split(document);
            log.info("Split into {} segments", segments.size());

            for (TextSegment segment : segments) {
                Embedding embedding = embeddingModel.embed(segment).content();
                embeddingStore.add(embedding, segment);
                allSegments.add(segment);
            }
            log.info("Successfully indexed {} segments", segments.size());
            log.info("--- Global URLs Detected ({}) ---", globalDetectedUrls.size());

        } catch (Exception e) {
            log.error("Error indexing document: " + documentPath, e);
            throw new RuntimeException("Failed to index document", e);
        }
    }

    @Override
    public String ask(String question) {
        log.info("\n=== Processing Question: {} ===", question);

        // 0. Generate Embedding
        Embedding queryEmbedding = embeddingModel.embed(question).content();

        // 1. Check Semantic Cache
        String cachedAnswer = semanticCache.getCachedAnswer(queryEmbedding);
        if (cachedAnswer != null) {
            return "[⚡ CACHE HIT] " + cachedAnswer;
        }

        // 2. Cache Miss - Proceed to RAG
        log.info("Cache Miss. Executing RAG pipeline...");

        List<EmbeddingMatch<TextSegment>> semanticMatches = embeddingStore.findRelevant(queryEmbedding, 8, 0.4);
        List<TextSegment> relevanceSegments = new ArrayList<>();
        semanticMatches.forEach(m -> relevanceSegments.add(m.embedded()));

        List<String> keywords = extractKeywords(question);
        if (!keywords.isEmpty()) {
            if (!allSegments.isEmpty()) {
                List<TextSegment> keywordMatches = allSegments.stream()
                        .filter(seg -> {
                            String text = seg.text().toLowerCase();
                            return keywords.stream().allMatch(k -> text.contains(k));
                        })
                        .limit(5)
                        .collect(Collectors.toList());
                relevanceSegments.addAll(keywordMatches);
            }
        }

        String context = relevanceSegments.stream()
                .distinct()
                .map(TextSegment::text)
                .collect(Collectors.joining("\n\n---\n\n"));

        if (context.isEmpty())
            context = "Nenhum trecho relevante encontrado via busca semântica.";

        String urlContext = globalDetectedUrls.isEmpty() ? "Nenhuma URL encontrada no documento."
                : String.join("\n", globalDetectedUrls);

        String prompt = String.format(
                """
                        Você é um Consultor Técnico e de Negócios especializado neste sistema.
                        Sua audiência inclui Product Owners (P.O.) e Desenvolvedores.

                        Responda à pergunta combinando visão de PROCESSO (Negócio) e DETALHES TÉCNICOS.

                        DIRETRIZES DE RESPOSTA OBRIGATÓRIAS:
                        1. **Explicação do Processo (Visão P.O.)**: Explique COMO o fluxo funciona em linguagem clara de negócio. Explique quem faz o que.
                        2. **Dados/Requisitos**: O que é obrigatório ter para realizar esse processo?
                        3. **Referências Técnicas (Visão Dev)**: Se houver, cite os serviços (GWSxx), Endpoints ou URLs base encontrados.

                        Use a lista de URLs globais abaixo para enriquecer a resposta técnica, se aplicável.

                        --- LISTA DE TODAS AS URLs NO ARQUIVO ---
                        %s

                        --- CONTEXTO DOS TRECHOS DO DOCUMENTO ---
                        %s

                        PERGUNTA: %s

                        RESPOSTA:
                        """,
                urlContext, context, question);

        String answer = chatModel.generate(prompt);
        log.info("Answer generated successfully.");

        // 3. Store in Semantic Cache
        semanticCache.cacheAnswer(question, queryEmbedding, answer);

        return answer;
    }

    private void extractGlobalUrls(String text) {
        Pattern urlPattern = Pattern.compile("https?://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]");
        Matcher matcher = urlPattern.matcher(text);
        while (matcher.find()) {
            String url = matcher.group();
            if (!url.contains("w3.org") &&
                    !url.contains("oasis-open.org") &&
                    !url.contains("purl.org") &&
                    !url.contains("xmlsoap.org")) {
                globalDetectedUrls.add(url);
            }
        }
    }

    private List<String> extractKeywords(String question) {
        List<String> k = new ArrayList<>();
        String q = question.toLowerCase();

        if (q.contains("credenciamento") || q.contains("cadastro")) {
            k.add("credencia");
            k.add("cadastro");
        }
        if (q.contains("fábrica") || q.contains("estabelecimento"))
            k.add("estab");

        if (q.contains("notificação") || q.contains("notificar"))
            k.add("notif");
        if (q.contains("selo"))
            k.add("selo");
        if (q.matches(".*gws\\d+.*")) {
            Matcher m = Pattern.compile("gws\\d+").matcher(q);
            if (m.find())
                k.add(m.group());
        }
        return k;
    }
}
