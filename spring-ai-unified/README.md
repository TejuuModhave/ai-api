# Spring AI Unified

A **production-style Spring AI backend** that consolidates every concept from the Telusko Spring AI course into one clean, well-structured Spring Boot application.

---

## 📐 Architecture

```
spring-ai-unified/
├── src/main/java/com/telusko/springai/
│   ├── SpringAiUnifiedApplication.java   ← Entry point
│   ├── config/
│   │   └── AppConfig.java               ← VectorStore bean (SimpleVectorStore / OpenAI embeddings)
│   ├── controller/
│   │   ├── ChatController.java          ← Chat, memory chat, prompt templates, output converters
│   │   ├── EmbeddingController.java     ← Embed, cosine similarity, vector search, RAG
│   │   ├── ImageController.java         ← DALL-E 3 generation + GPT-4o Vision description
│   │   └── AudioController.java         ← TTS (text→MP3) + Whisper STT (audio→text)
│   ├── service/
│   │   ├── ChatService.java             ← Core chat logic (simple, memory, prompt templates)
│   │   ├── EmbeddingService.java        ← Embedding + similarity + semantic search
│   │   ├── ImageService.java            ← Image generation + vision description
│   │   └── AudioService.java            ← TTS + STT / transcription
│   ├── rag/
│   │   ├── DataInitializer.java         ← Loads product_details.txt into vector store on startup
│   │   └── RagService.java              ← QuestionAnswerAdvisor-based RAG
│   ├── model/
│   │   ├── ApiResponse.java             ← Generic response wrapper {success, message, data}
│   │   └── Movie.java                   ← Structured output model for BeanOutputConverter
│   ├── exception/
│   │   └── GlobalExceptionHandler.java  ← Centralised error handling
│   └── util/
│       └── VectorMathUtil.java          ← Cosine similarity math utility
└── src/main/resources/
    ├── application.properties           ← All configuration (API keys via env vars)
    └── product_details.txt              ← Sample product knowledge base for RAG
```

---

## 🚀 Integrated AI Features

| Feature | Endpoint | Description |
|---|---|---|
| **Simple Chat** | `GET /api/chat/{message}` | Single-turn Q&A with GPT-4o-mini |
| **Memory Chat** | `POST /api/chat/memory` | Multi-turn chat with sliding-window conversation history |
| **Movie Recommendation** | `POST /api/chat/recommend` | Prompt template with genre, year, language variables |
| **Top Movies (List)** | `GET /api/chat/movies?name=` | Structured list output via `ListOutputConverter` |
| **Best Movie (Bean)** | `GET /api/chat/movie?name=` | Structured JSON bean via `BeanOutputConverter` |
| **Text Embedding** | `POST /api/embedding/embed` | Generate float[] embedding vector (text-embedding-3-large) |
| **Cosine Similarity** | `POST /api/embedding/similarity` | Semantic similarity score (0–100%) between two texts |
| **Semantic Search** | `POST /api/embedding/search` | Top-K vector store similarity search over product data |
| **RAG Q&A** | `POST /api/embedding/rag` | Retrieval-Augmented Generation over product knowledge base |
| **Image Generation** | `GET /api/image/generate?prompt=` | HD 1024×1024 image from DALL-E 3 |
| **Image Description** | `POST /api/image/describe` | Describe/analyse uploaded image via GPT-4o Vision |
| **Text-to-Speech** | `POST /api/audio/tts` | Convert text to MP3 audio bytes (TTS-1, alloy voice) |
| **Speech-to-Text** | `POST /api/audio/stt` | Transcribe audio file to text via Whisper |

---

## 🔐 Environment Variables

Set these before running the application:

| Variable | Description | Required |
|---|---|---|
| `OPENAI_API_KEY` | Your OpenAI API key (starts with `sk-`) | **Yes** |

### Setting on Windows (PowerShell)
```powershell
$env:OPENAI_API_KEY = "sk-your-key-here"
```### Setting on macOS / Linux (bash)
```bash
export OPENAI_API_KEY="sk-your-key-here"
```

> **Ollama** is optional and used for local models. If you have Ollama running on `http://localhost:11434` with `llama3.2` pulled, it will auto-configure. Otherwise no action required.

---

## ⚙️ Configuration (`application.properties`)

| Property | Default | Notes |
|---|---|---|
| `spring.ai.openai.api-key` | `${OPENAI_API_KEY}` | Set via environment variable |
| `spring.ai.openai.chat.options.model` | `gpt-4o-mini` | Change to `gpt-4o` for better quality |
| `spring.ai.openai.embedding.options.model` | `text-embedding-3-large` | 3072-dimension vectors |
| `spring.ai.openai.image.options.model` | `dall-e-3` | DALL-E 3 for HD images |
| `spring.ai.openai.audio.speech.options.voice` | `alloy` | TTS voice: alloy, echo, fable, onyx, nova, shimmer |
| `spring.ai.ollama.base-url` | `http://localhost:11434` | Local Ollama endpoint |
| `server.port` | `8080` | Application port |

---

## 🏗️ Build & Run

### Prerequisites
- Java 21+
- Maven 3.9+ (or use the included `mvnw` wrapper)
- An OpenAI API key

### 1. Clone / open the project
```powershell
cd "c:\GITHUB SB projects\SpringAITelusko\spring-ai-unified"
```

### 2. Set your API key
```powershell
$env:OPENAI_API_KEY = "sk-your-actual-key"
```

### 3. Build
```powershell
.\mvnw clean package -DskipTests
```

### 4. Run
```powershell
.\mvnw spring-boot:run
```

The application starts on **http://localhost:8080**.

---

## 🧪 Example API Calls (curl)

```bash
# Simple chat
curl "http://localhost:8080/api/chat/What%20is%20Spring%20AI"

# Movie recommendation
curl -X POST "http://localhost:8080/api/chat/recommend" \
     -d "type=thriller&year=2023&lang=English"

# RAG product Q&A
curl -X POST "http://localhost:8080/api/embedding/rag" \
     -d "query=What wireless earbuds are available?"

# Cosine similarity
curl -X POST "http://localhost:8080/api/embedding/similarity" \
     -d "text1=king&text2=queen"

# Generate image
curl "http://localhost:8080/api/image/generate?prompt=A%20futuristic%20city%20at%20sunset"

# Text-to-speech (save output as MP3)
curl -X POST "http://localhost:8080/api/audio/tts" \
     -d "text=Hello from Spring AI" \
     --output speech.mp3

# Speech-to-text
curl -X POST "http://localhost:8080/api/audio/stt" \
     -F "file=@recording.mp3" \
     -F "language=en"
```

---

## 🔄 Migrating to a Persistent Vector Store

The default vector store is **in-memory** (`SimpleVectorStore`). To switch to **PostgreSQL + pgvector** or **Redis**:

1. Add the relevant Spring AI starter dependency to `pom.xml`
2. Replace the `vectorStore` bean in `AppConfig.java` with the appropriate builder
3. Add connection properties to `application.properties`

Refer to the original example folders `SpringAICode_Le_PG_Vector_Store_*` and `SpringAICode_Le_Redis_Vector_Store_*` in this repository for reference implementations.

---

## 📦 Tech Stack

| Technology | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.0 |
| Spring AI | 1.0.0 |
| Lombok | Latest (via Spring Boot BOM) |
| Maven | 3.9+ |

---

## 📁 Source Example Folders (Reference)

This application was consolidated from **45 individual example projects**. Key source folders mapped to features:

| Source Folder | Feature Integrated |
|---|---|
| `SpringAICode_Le_Asking_Question_to_Open_AI_Model` | Simple chat |
| `SpringAICode_Le_Spring_AI_Memory_Advisor` | Memory chat |
| `SpringAICode_Le_Prompt_Template` / `Implementing_Prompt_Template` | Prompt templates |
| `SpringAICode_Le_Bean_Output_Converter` / `Bean_Output_Converter_with_List` | Structured output (Bean + List) |
| `SpringAICode_Le_Embedding_using_Spring_AI` / `Cosine_Similarity_implementation` | Embeddings & cosine similarity |
| `SpringAICode_Le_Simple_Vectore_Store` / `Token_Text_Splitter` | Vector store + chunking |
| `SpringAICode_Le_RAG_Implementation` | RAG with QuestionAnswerAdvisor |
| `SpringAICode_Le_OpenAI_Image_Model` / `ImagePrompt_and_Response` / `Implementing_describe_Image` | Image gen + Vision |
| `SpringAICode_Le_Audio_Speech_Model_TTS` / `Audio_Transcription_Model_Speech_to_Text` | TTS + STT |
