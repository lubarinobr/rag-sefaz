# Search AI - RAG System with PostgreSQL Vector Database

A powerful **Retrieval-Augmented Generation (RAG)** system using **Google Gemini**, **PostgreSQL with pgvector**, and **LangChain4j** for intelligent document search and Q&A.

## 🚀 Features

- ✅ **Google Gemini Integration** - AI-powered chat and text generation
- ✅ **Vector Database** - PostgreSQL with pgvector for semantic search
- ✅ **PDF Processing** - Extract and index PDF documents
- ✅ **RAG (Retrieval-Augmented Generation)** - Context-aware AI responses
- ✅ **Local Embeddings** - No API calls needed for text embeddings
- ✅ **Docker Support** - Easy PostgreSQL setup with Docker Compose

## 📋 Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **Docker** and **Docker Compose**
- **Google AI API Key** ([Get one here](https://makersuite.google.com/app/apikey))

## 🛠️ Setup

### 1. Clone and Configure

```bash
cd /Users/matheus.lubarino/Documents/workspace/search-ai
```

### 2. Set Up Environment Variables

Copy `.env.example` to `.env` and add your Google AI API key:

```bash
cp .env.example .env
```

Edit `.env` and add your API key:

```env
# Google AI API Key (Required)
GOOGLE_AI_API_KEY=your-actual-api-key-here

# Gemini Model Configuration
GEMINI_MODEL_NAME=gemini-1.5-flash
GEMINI_TEMPERATURE=0.7
GEMINI_MAX_TOKENS=1000

# PostgreSQL Configuration (defaults work with Docker Compose)
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=searchai
POSTGRES_USER=searchai
POSTGRES_PASSWORD=searchai123
POSTGRES_URL=jdbc:postgresql://localhost:5432/searchai
```

### 3. Start PostgreSQL with pgvector

```bash
docker-compose up -d
```

Check if PostgreSQL is running:

```bash
docker-compose ps
```

### 4. Build the Project

```bash
mvn clean install
```

## 🎯 Usage

### Basic Gemini Chat Example

```bash
mvn exec:java -Dexec.mainClass="com.ai.GeminiExample"
```

### RAG Example (PDF Search + AI Q&A)

```bash
mvn exec:java -Dexec.mainClass="com.ai.RAGExample"
```

This will:
1. Load and index the PDF document
2. Perform semantic search
3. Answer questions using retrieved context

## 📚 Code Examples

### 1. Simple Chat with Gemini

```java
import com.ai.GeminiExample;

GeminiExample gemini = new GeminiExample();
String response = gemini.chat("What is quantum computing?");
System.out.println(response);
```

### 2. Index a PDF Document

```java
import com.database.VectorDatabaseService;
import com.document.DocumentProcessor;
import dev.langchain4j.data.document.Document;

DocumentProcessor processor = new DocumentProcessor();
VectorDatabaseService vectorDb = new VectorDatabaseService();

Document doc = processor.loadPdf("path/to/your/document.pdf");
vectorDb.addDocument(doc);
```

### 3. Semantic Search

```java
import com.database.VectorDatabaseService;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.data.segment.TextSegment;

VectorDatabaseService vectorDb = new VectorDatabaseService();
List<EmbeddingMatch<TextSegment>> results = vectorDb.search("your query", 5);

for (EmbeddingMatch<TextSegment> match : results) {
    System.out.println("Score: " + match.score());
    System.out.println("Text: " + match.embedded().text());
}
```

### 4. RAG (Question Answering)

```java
import com.ai.RAGExample;

RAGExample rag = new RAGExample();

// Index your documents
rag.indexPdf("path/to/document.pdf");

// Ask questions
String answer = rag.ask("What is the main topic of the document?");
System.out.println(answer);
```

## 🏗️ Project Structure

```
src/main/java/com/
├── ai/
│   ├── GeminiExample.java      # Simple Gemini chat example
│   └── RAGExample.java          # RAG implementation
├── config/
│   └── EnvConfig.java           # Environment configuration
├── database/
│   └── VectorDatabaseService.java  # Vector DB operations
├── document/
│   └── DocumentProcessor.java   # PDF processing
└── Main.java                    # Main entry point

docker-compose.yml               # PostgreSQL with pgvector
init-db.sql                      # Database initialization
.env                             # Environment variables (gitignored)
.env.example                     # Environment template
```

## 🔧 Technologies

| Technology | Purpose |
|------------|---------|
| **LangChain4j** (0.36.2) | LLM orchestration framework |
| **Google Gemini** | AI model for chat and generation |
| **PostgreSQL + pgvector** | Vector database for embeddings |
| **AllMiniLmL6V2** | Local embedding model (384 dimensions) |
| **Apache PDFBox** | PDF document parsing |
| **Lombok** | Reduce boilerplate code |
| **SLF4J** | Logging |

## 📊 Database Schema

The vector database automatically creates the following table:

```sql
CREATE TABLE embeddings (
    id UUID PRIMARY KEY,
    embedding VECTOR(384),  -- 384 dimensions for AllMiniLmL6V2
    text TEXT,
    metadata JSONB
);
```

## 🐳 Docker Commands

```bash
# Start PostgreSQL
docker-compose up -d

# Stop PostgreSQL
docker-compose down

# View logs
docker-compose logs -f postgres

# Restart PostgreSQL
docker-compose restart

# Remove all data (WARNING: deletes all embeddings)
docker-compose down -v
```

## 🔍 Available Gemini Models

- **`gemini-1.5-flash`** - Fast and efficient (recommended)
- **`gemini-1.5-pro`** - More capable, slower
- **`gemini-1.5-pro-vision`** - Supports images

Change the model in `.env`:

```env
GEMINI_MODEL_NAME=gemini-1.5-pro
```

## 🚨 Troubleshooting

### PostgreSQL Connection Issues

```bash
# Check if PostgreSQL is running
docker-compose ps

# Check logs
docker-compose logs postgres

# Restart PostgreSQL
docker-compose restart postgres
```

### API Key Issues

Make sure your `.env` file has the correct API key:

```bash
cat .env | grep GOOGLE_AI_API_KEY
```

### Build Issues

```bash
# Clean and rebuild
mvn clean install -U

# Skip tests if needed
mvn clean install -DskipTests
```

## 📖 Resources

- [LangChain4j Documentation](https://docs.langchain4j.dev/)
- [Google AI Studio](https://makersuite.google.com/)
- [Gemini API Docs](https://ai.google.dev/docs)
- [pgvector Documentation](https://github.com/pgvector/pgvector)

## 🎓 How RAG Works

1. **Document Ingestion**: PDFs are parsed and split into chunks
2. **Embedding Generation**: Each chunk is converted to a 384-dim vector
3. **Storage**: Vectors are stored in PostgreSQL with pgvector
4. **Query**: User question is converted to a vector
5. **Retrieval**: Similar document chunks are found using cosine similarity
6. **Generation**: Gemini generates an answer using the retrieved context

## 🔐 Security Notes

- ✅ `.env` is gitignored - your API keys are safe
- ✅ Use environment variables for all sensitive data
- ✅ Never commit API keys to version control

## 📝 License

This project is for educational and development purposes.

---

**Built with ❤️ using LangChain4j, Google Gemini, and PostgreSQL**
