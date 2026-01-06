# RAG System Analysis - Endpoint Retrieval Issue

## Problem Identified

When asking "qual endpoint eu posso fazer uma notificação de selos?", the RAG system is not finding the correct answer even though it retrieves relevant segments.

## Root Causes

### 1. **Document Structure**
The PDF contains technical specifications spread across multiple pages. API endpoints and their descriptions are often separated by:
- Tables
- Code examples
- Multiple paragraphs

### 2. **Chunking Strategy**
- Current chunk size: 250-300 characters
- This breaks up endpoint definitions from their context
- Example: "EndpointAddress" appears in one chunk, but the actual URL might be in another

### 3. **Semantic Search Limitations**
- The embedding model finds semantically similar text
- But "endpoint para notificação" might not be semantically close to the actual endpoint URL
- URLs and technical specifications don't embed well

## What Was Found

The debug run revealed:
- ✅ Found: `https://portal.fazenda.sp.gov.br/servicos/selofiscalagua`
- ✅ Found: References to "EndpointAddress" and "STS"
- ❌ Missing: Specific API endpoint for notifications

## Solutions

### Solution 1: Hybrid Search (Recommended)
Combine semantic search with keyword search:

```java
// 1. Semantic search for context
List<EmbeddingMatch<TextSegment>> semanticResults = vectorDb.search(question, 5);

// 2. Keyword search for technical terms
List<TextSegment> keywordResults = searchByKeywords(document, ["endpoint", "notificação", "POST", "GET"]);

// 3. Combine results
List<TextSegment> combined = merge(semanticResults, keywordResults);
```

### Solution 2: Larger Context Window
Increase chunk size for technical documents:

```java
DocumentSplitters.recursive(
    800,  // Larger chunks to keep endpoint + description together
    200   // More overlap
)
```

### Solution 3: Metadata Enrichment
Add metadata during indexing:

```java
if (segment.contains("http") || segment.contains("endpoint")) {
    segment.metadata().put("hasEndpoint", "true");
    segment.metadata().put("type", "technical");
}
```

### Solution 4: Multiple Queries
Ask multiple related questions:

```java
String[] queries = {
    "endpoint notificação selos",
    "API selos",
    "web service notificação",
    "URL notificação"
};

// Combine results from all queries
```

### Solution 5: Post-Processing
Search retrieved chunks for patterns:

```java
Pattern urlPattern = Pattern.compile("https?://[\\w./]+");
Pattern endpointPattern = Pattern.compile("(POST|GET|PUT|DELETE)\\s+/[\\w/]+");

// Extract all URLs and endpoints from retrieved chunks
```

## Recommended Implementation

Create an enhanced RAG that combines multiple strategies:

```java
public class EnhancedRAG {
    
    public String ask(String question) {
        // 1. Semantic search
        List<TextSegment> semantic = semanticSearch(question, 10);
        
        // 2. Extract technical terms from question
        List<String> keywords = extractKeywords(question); // ["endpoint", "notificação"]
        
        // 3. Filter chunks that contain keywords
        List<TextSegment> filtered = semantic.stream()
            .filter(seg -> containsAny(seg.text(), keywords))
            .collect(Collectors.toList());
        
        // 4. Extract URLs/endpoints from chunks
        Set<String> endpoints = extractEndpoints(filtered);
        
        // 5. Build enhanced context
        String context = buildContext(filtered, endpoints);
        
        // 6. Ask Gemini with enhanced prompt
        return askGemini(context, question, endpoints);
    }
}
```

## Next Steps

1. **Manual Inspection**: Check the PDF to find the actual endpoint
2. **Implement Hybrid Search**: Combine semantic + keyword search
3. **Add Metadata**: Tag chunks with technical indicators
4. **Increase Context**: Use larger chunks for technical docs
5. **Pattern Extraction**: Extract URLs/endpoints from retrieved text

## Quick Fix

For immediate results, try:

```java
// Search for broader terms
rag.ask("quais são todos os endpoints ou URLs mencionados no documento?");

// Then filter manually or with a second query
rag.ask("qual desses endpoints é usado para notificação?");
```

## Testing

Run the DebugRAG to see exactly what's being retrieved:

```bash
mvn exec:java -Dexec.mainClass="com.ai.DebugRAG"
```

This will show:
- Exact text segments retrieved
- Similarity scores
- What Gemini sees as context

---

**Conclusion**: The RAG system is working correctly for semantic search, but technical documents with specific endpoints require hybrid search combining semantic similarity with keyword matching and pattern extraction.
