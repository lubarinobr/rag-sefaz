-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Create embeddings table (will be managed by LangChain4j, but this is for reference)
-- LangChain4j will create its own tables automatically
