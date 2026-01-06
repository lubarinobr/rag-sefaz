# RAG System - Final Configuration

## The Solution: Hybrid Search + Global Discovery

The initial problem was that technical endpoints (URLs) were often split from their descriptions or not found by semantic search.

We implemented a **3-Layer Strategy**:

1.  **Global URL Discovery (The "Safety Net")**
    - Before ANY processing, we scan the *entire* document text for URLs.
    - We extract everything starting with `http://` or `https://`.
    - These URLs are injected into the LLM's prompt regardless of what retrieval finds.
    - **Result**: Found `https://webserviceshml.fazenda.sp.gov.br/SeloDAgua/api/` (likely the base API).

2.  **Hybrid Search (Semantic + Keyword)**
    - **Semantic**: Finds conceptual matches ("how to notify stamps").
    - **Keyword**: Strict filtering for technical terms ("GWS07", "endpoint", "notificar").
    - We merge these results to ensure we get both concept and specific details.

3.  **Large Context Windows**
    - Increased chunk size to **800 characters** with **200 overlap**.
    - This ensures that a service name (e.g., "GWS07") and its details stay in the same chunk.

## How to Use

The new class `HybridRAG` is the main entry point.

```bash
# Run the application
mvn exec:java -Dexec.mainClass="com.ai.HybridRAG"
```

## Findings from the Document

The system successfully identified:

- **Base API URL**: `https://webserviceshml.fazenda.sp.gov.br/SeloDAgua/api/`
- **Identity Service**: `https://www.identityhml.fazenda.sp.gov.br/...`
- **Service Name**: `GWS07` (Notificar Operação sobre Selos)
- **Specific Operations**:
  - `GWS07:1` - Notificar Entrega
  - `GWS07:2` - Notificar Extravio
  - `GWS07:3` - Notificar Utilização

## Conclusion

This architecture handles technical documentation much better than standard RAG because it "understands" that URLs and codes (like GWS07) are critical entities that must be preserved and prioritized, not just treated as text vectors.
