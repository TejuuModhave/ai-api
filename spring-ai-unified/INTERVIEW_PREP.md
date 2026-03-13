# Spring AI Unified — Project Workflow & Interview Prep

---

## 1. Project Overview (What to say in 30 seconds)

> "I built a single unified Spring Boot backend that integrates multiple OpenAI AI features —
> chat with memory, RAG-based Q&A over a product knowledge base, text embeddings with cosine
> similarity, DALL-E 3 image generation, GPT-4o Vision for image analysis, and OpenAI Whisper
> for audio transcription. The project follows a clean layered architecture with controllers,
> services, a dedicated RAG layer, and centralised exception handling."

---

## 2. Full Project Workflow (How It All Works)

### Application Startup Flow

```
Application starts
       │
       ▼
DataInitializer.initData() runs (@PostConstruct)
       │
       ├── Reads product_details.txt from classpath
       ├── Splits text into ~100-token chunks (TokenTextSplitter)
       ├── Sends each chunk to OpenAI Embedding API → float[] vector
       └── Stores all vectors in SimpleVectorStore (in-memory)
       │
       ▼
Application ready on http://localhost:8080
```

### Chat Request Flow

```
Client sends: GET /api/chat/What is Spring AI?
       │
       ▼
ChatController.chat(message)
       │
       ▼
ChatService.chat(message)
       │
       ├── simpleChatClient.prompt(message).call().chatResponse()
       ├── OpenAI GPT-4o-mini processes the message
       └── Returns the text response
       │
       ▼
ApiResponse.ok(answer) → JSON response to client
```

### Memory Chat Flow

```
Client sends: POST /api/chat/memory?message=Who are you?
       │
       ▼
ChatController.chatWithMemory(message)
       │
       ▼
ChatService.chatWithMemory(message)
       │
       ├── memoryChatClient (has MessageChatMemoryAdvisor attached)
       ├── MessageWindowChatMemory stores previous messages in memory
       ├── Each new message is sent WITH the conversation history
       └── AI responds with context of previous turns
       │
       ▼
ApiResponse.ok(answer) → JSON response
```

### RAG (Retrieval-Augmented Generation) Flow

```
Client sends: POST /api/embedding/rag?query=Which earbuds are cheap?
       │
       ▼
EmbeddingController.ragQuery(query)
       │
       ▼
RagService.answerWithRag(query)
       │
       ├── QuestionAnswerAdvisor intercepts the prompt BEFORE it goes to LLM
       ├── Converts the query into an embedding vector
       ├── Searches SimpleVectorStore for the top-K most similar chunks
       ├── Injects those chunks as context into the prompt:
       │     "Based on the following context: [product chunks]... answer: Which earbuds are cheap?"
       └── Sends the enriched prompt to GPT-4o-mini
       │
       ▼
LLM responds with a grounded, accurate answer
       │
       ▼
ApiResponse.ok(answer) → JSON response
```

### Embedding + Similarity Flow

```
Client sends: POST /api/embedding/similarity?text1=king&text2=queen
       │
       ▼
EmbeddingController.similarity(text1, text2)
       │
       ▼
EmbeddingService.cosineSimilarity(text1, text2)
       │
       ├── embeddingModel.embed("king")  → float[3072]
       ├── embeddingModel.embed("queen") → float[3072]
       └── VectorMathUtil.cosineSimilarity(e1, e2)
             │
             ├── dotProduct = sum(e1[i] * e2[i])
             ├── norm1 = sqrt(sum(e1[i]^2))
             ├── norm2 = sqrt(sum(e2[i]^2))
             └── result = (dotProduct / norm1 * norm2) * 100
       │
       ▼
Returns: e.g. 87.4 (meaning 87.4% semantically similar)
```

### Image Generation Flow

```
Client sends: GET /api/image/generate?prompt=A futuristic city at sunset
       │
       ▼
ImageController.generate(prompt)
       │
       ▼
ImageService.generateImage(prompt)
       │
       ├── Creates ImagePrompt with OpenAiImageOptions (HD, 1024x1024, natural style)
       ├── Calls DALL-E 3 via OpenAiImageModel
       └── Returns the URL of the generated image
       │
       ▼
ApiResponse.ok(imageUrl) → JSON response
```

### Audio Flow (TTS + STT)

```
TTS Flow:
Client sends: POST /api/audio/tts?text=Hello from Spring AI
       │
       ▼
AudioService.textToSpeech(text)
       │
       ├── OpenAiAudioSpeechModel.call(text)
       └── Returns raw MP3 bytes
       │
       ▼
Response with Content-Type: audio/mpeg (downloadable .mp3)

─────────────────────────────────────────────────────────

STT Flow:
Client sends: POST /api/audio/stt (multipart: file + language)
       │
       ▼
AudioService.speechToText(file, language)
       │
       ├── Builds OpenAiAudioTranscriptionOptions (language, TEXT format)
       ├── Sends audio file to OpenAI Whisper model
       └── Returns transcribed text
       │
       ▼
ApiResponse.ok(transcript) → JSON response
```

---

## 3. Key Classes Explained Simply

### `AppConfig.java`
Defines the `VectorStore` bean. Uses `SimpleVectorStore` which stores vectors in memory. No database needed. Can be swapped for pgvector or Redis for production.

### `DataInitializer.java`
Runs once when the app starts. Reads the product text file, splits it into chunks, converts each chunk into an embedding vector, and stores them in the vector store. This is what makes RAG possible.

### `ChatService.java`
Has two chat clients:
- `simpleChatClient` — stateless, used for one-off questions
- `memoryChatClient` — has `MessageChatMemoryAdvisor` attached, remembers conversation history

### `RagService.java`
Uses `QuestionAnswerAdvisor` which automatically retrieves relevant document chunks from the vector store and injects them into the prompt before the LLM processes it.

### `EmbeddingService.java`
Converts text into float vectors using OpenAI's `text-embedding-3-large` model (3072 dimensions). Also computes cosine similarity and does semantic search.

### `VectorMathUtil.java`
Pure math utility for cosine similarity calculation. Separated out so it is reusable and testable independently.

### `GlobalExceptionHandler.java`
A single `@RestControllerAdvice` that catches all exceptions across all controllers and returns a consistent `ApiResponse` error object instead of Spring's default error format.

### `ApiResponse<T>`
A generic wrapper used for every API response:
```json
{ "success": true, "message": "OK", "data": "..." }
```

---

## 4. Interview Questions & Best Answers

---

### BASICS

**Q: Can you explain your project in simple terms?**
> "It's a Spring Boot backend that acts as a gateway to multiple OpenAI features. You can chat with the AI, ask questions about products using RAG, generate images, transcribe audio, and compute how semantically similar two pieces of text are — all through clean REST APIs."

---

**Q: Why did you choose Spring AI over something like LangChain4j?**
> "Spring AI integrates natively with the Spring ecosystem. It uses familiar Spring patterns like dependency injection, auto-configuration, and `application.properties` for API keys. Since the project was already Spring Boot, Spring AI was the natural fit and required minimal boilerplate."

---

**Q: What version of Spring Boot and Spring AI did you use and why?**
> "Spring Boot 3.5.0 and Spring AI 1.0.0 GA — the latest stable releases at the time. I specifically avoided snapshot versions because they can break between releases."

---

### RAG QUESTIONS (Most likely to be asked)

**Q: What is RAG? Explain it simply.**
> "RAG stands for Retrieval-Augmented Generation. The problem with plain LLMs is that they only know what they were trained on. If you ask about your specific products, they won't know. RAG solves this by first searching your own data for relevant information, then injecting that information into the prompt before the LLM answers. So the LLM answers based on YOUR data, not just its training."

---

**Q: How did you implement RAG in this project?**
> "On startup, I read a product text file, split it into chunks using `TokenTextSplitter`, converted each chunk into a vector embedding using OpenAI's embedding model, and stored them in a `SimpleVectorStore`. When a user asks a question, `QuestionAnswerAdvisor` converts the question into a vector, finds the most similar chunks from the store, and automatically injects them as context into the LLM prompt."

---

**Q: What is `QuestionAnswerAdvisor`?**
> "It's a Spring AI advisor that wraps the chat client. Before the prompt is sent to the LLM, the advisor intercepts it, performs a vector search for relevant documents, and adds those documents to the prompt as context. It's basically RAG implemented as a Spring AI advisor pattern."

---

**Q: Why did you use `TokenTextSplitter` with 100 tokens and 30 overlap?**
> "Documents need to be split into smaller chunks before embedding because embedding models have token limits, and smaller chunks give more precise search results. I used 100-token chunks so the meaning is preserved in each chunk. The 30-token overlap ensures that sentences that span two chunks don't lose context — the overlapping part appears in both chunks."

---

**Q: What is `SimpleVectorStore` and what are its limitations?**
> "It's an in-memory vector store provided by Spring AI. It's great for development and demos — no database setup needed. But it loses all data when the application restarts. For production, you'd replace it with a persistent store like PostgreSQL with pgvector or Redis."

---

### EMBEDDINGS QUESTIONS

**Q: What is an embedding?**
> "An embedding is a list of floating-point numbers (a vector) that represents the semantic meaning of text. For example, the words 'king' and 'queen' would produce similar vectors because they are semantically related. The model I used — text-embedding-3-large — produces 3072-dimensional vectors."

---

**Q: What is cosine similarity and how did you calculate it?**
> "Cosine similarity measures the angle between two vectors. If they point in the same direction, they're similar (score = 100%). If they're perpendicular, they're unrelated (score = 0%). The formula is: dot product of the two vectors divided by the product of their magnitudes. I implemented this manually in `VectorMathUtil` to show the underlying math."

---

**Q: Why is cosine similarity used instead of Euclidean distance for text?**
> "Because cosine similarity measures the angle (direction) between vectors, not their absolute distance. Two texts can have very different length embeddings but still be semantically similar. Cosine similarity is scale-invariant, which makes it more reliable for comparing text meanings."

---

### CHAT & MEMORY QUESTIONS

**Q: How does the memory chat work?**
> "I built a `memoryChatClient` using `ChatClient.Builder` with a `MessageChatMemoryAdvisor` attached. This advisor uses `MessageWindowChatMemory` which keeps the last N messages in memory. Every time you send a new message, the advisor automatically prepends the conversation history to the prompt, so the AI has context of what was said before."

---

**Q: What is `PromptTemplate` and why did you use it?**
> "A `PromptTemplate` is a string with placeholders like `{type}`, `{year}`, `{lang}` that get filled in at runtime. Instead of building prompt strings with concatenation, you use a template which is cleaner, safer from injection, and easier to maintain. I used it for the movie recommendation feature."

---

**Q: What is `BeanOutputConverter`?**
> "It tells Spring AI to parse the LLM's text response into a Java object. Spring AI automatically adds formatting instructions to the prompt (like 'respond in JSON with these fields') and then deserializes the response into your class. I used it to get a `Movie` object with fields like `movieName`, `leadActor`, `director`, and `year`."

---

### IMAGE & AUDIO QUESTIONS

**Q: How does image generation work in this project?**
> "I use `OpenAiImageModel` with `OpenAiImageOptions` to call DALL-E 3. You send a text prompt, and the API returns a URL pointing to the generated image. I configured it for HD quality at 1024x1024 resolution with a natural style."

---

**Q: How does image analysis (Vision) work?**
> "GPT-4o supports multimodal input. Using Spring AI's `ChatClient`, I attach an uploaded image file as a `media` resource alongside the text prompt. The model then processes both the image and the text together and returns a description."

---

**Q: How does the TTS endpoint return audio?**
> "The `OpenAiAudioSpeechModel.call(text)` method returns raw MP3 bytes. I set the HTTP response `Content-Type` to `audio/mpeg` and add a `Content-Disposition` header so the browser treats it as a downloadable MP3 file."

---

### ARCHITECTURE QUESTIONS

**Q: Why did you separate controllers and services?**
> "Following the Single Responsibility Principle. Controllers only handle HTTP — request parsing, validation, and response formatting. Services contain all the business logic and AI calls. This makes the code easier to test, maintain, and extend."

---

**Q: What is `@RestControllerAdvice` and why did you use it?**
> "It's a Spring annotation that creates a global exception handler. Instead of writing try-catch in every controller, any exception thrown anywhere in the application is caught here and converted into a consistent `ApiResponse` error object with the right HTTP status code."

---

**Q: What is the `ApiResponse<T>` wrapper and why use it?**
> "It's a generic response wrapper with `success`, `message`, and `data` fields. Every endpoint returns the same structure, which makes the API predictable for frontend developers or API clients. They always know to check `success` first."

---

**Q: How would you scale this to production?**
> "Replace `SimpleVectorStore` with a persistent store like PostgreSQL + pgvector. Add Spring Security with JWT for authentication. Use connection pooling for the embedding model calls. For high traffic, add a caching layer (Redis) for repeated embedding lookups. Switch from synchronous `call()` to streaming `stream()` with Server-Sent Events for better chat UX. Also, move to a proper secrets manager like AWS Secrets Manager instead of environment variables."

---

**Q: How are API keys secured in this project?**
> "The OpenAI API key is injected via the environment variable `OPENAI_API_KEY`. In `application.properties` it's referenced as `${OPENAI_API_KEY}`. This means the actual key is never hardcoded in the source code or committed to Git."

---

## 5. One-Line Definitions (Quick Revision)

| Term | One-Line Definition |
|---|---|
| **Spring AI** | Spring's library to easily integrate AI models into Spring Boot apps |
| **LLM** | A large language model (like GPT-4o) that generates text responses |
| **Embedding** | A float array that numerically represents the meaning of text |
| **Vector Store** | A database that stores and searches embeddings |
| **RAG** | Retrieve your own data first, then let the LLM answer using it |
| **Cosine Similarity** | How similar two vectors are, expressed as a percentage |
| **TokenTextSplitter** | Splits large text into smaller chunks for embedding |
| **QuestionAnswerAdvisor** | Spring AI's built-in RAG advisor |
| **ChatMemory** | Stores conversation history so the AI remembers previous messages |
| **PromptTemplate** | A prompt with `{placeholder}` variables filled at runtime |
| **BeanOutputConverter** | Parses LLM's JSON response directly into a Java object |
| **ListOutputConverter** | Parses LLM's response into a Java List |
| **DALL-E 3** | OpenAI's image generation model |
| **Whisper** | OpenAI's speech-to-text model |
| **TTS-1** | OpenAI's text-to-speech model |
| **SimpleVectorStore** | In-memory vector store (no DB, resets on restart) |
