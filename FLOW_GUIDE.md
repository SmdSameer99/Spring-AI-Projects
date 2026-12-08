# Spring Boot + Spring AI Learning Guide (Local Ollama Edition)

Welcome! This project (**SpringProjectMCP**) is a clean, beginner-friendly Spring Boot + Spring AI starter designed to grow step by step as you learn.

---

## Step 1: Local LLM with Ollama (`qwen2.5-coder:3b`)

In this first lesson, your Spring Boot app connects to a **local Ollama** server running the `qwen2.5-coder:3b` model and exposes simple REST endpoints to chat with it.

### 1. Prerequisites & Ollama Setup

Before running the Spring Boot app, make sure Ollama is installed and the model is downloaded locally:

1. **Pull the model** (one-time download):
   ```bash
   ollama pull qwen2.5-coder:3b
   ```
2. **Verify Ollama is running** (Ollama usually runs in the background on port `11434`; if not, start it):
   ```bash
   ollama serve
   ```
3. **Check installed models**:
   ```bash
   ollama list
   ```
   You should see `qwen2.5-coder:3b` in the list.

---

## 2. Project Structure

```text
SpringProjectMCP/
├── pom.xml                                        # Maven dependencies (Spring Boot 3.5.5 + Spring AI 1.0.2)
├── LEARNING_GUIDE.md                              # This learning & architecture guide
└── src/
    ├── main/
    │   ├── java/com/LearnSpring/SpringProjectMCP/
    │   │   ├── SpringProjectMcpApplication.java   # Main entry point (@SpringBootApplication)
    │   │   ├── config/
    │   │   │   └── McpServerConfig.java           # Step 6: Exposes @Tool methods over MCP
    │   │   ├── controller/
    │   │   │   └── ChatController.java            # HTTP endpoints (/api/health, /api/chat)
    │   │   ├── service/
    │   │   │   └── ChatService.java               # Calls Ollama using Spring AI's ChatClient
    │   │   ├── tool/
    │   │   │   └── LearningTools.java             # Step 5: @Tool Java methods callable by the LLM
    │   │   └── dto/
    │   │       ├── ChatRequest.java               # Request JSON model (Java record)
    │   │       ├── SystemChatRequest.java         # Step 2: Request with custom systemPrompt
    │   │       ├── StudyGuide.java                # Step 3: Structured output Java record
    │   │       ├── QuizQuestion.java              # Step 3: Structured list item Java record
    │   │       ├── MemoryMessage.java             # Step 4: Stored chat memory message record
    │   │       └── ChatResponse.java              # Response JSON model (Java record)
    │   └── resources/
    │       └── application.properties             # App & Ollama settings (base-url, model, temperature)
    └── test/
        └── java/com/LearnSpring/SpringProjectMCP/
            ├── SpringProjectMcpApplicationTests.java  # Full Spring context test
            ├── config/
            │   └── McpServerConfigTest.java           # Unit test for MCP ToolCallbackProvider
            ├── controller/
            │   └── ChatControllerTest.java            # Web layer tests (MockMvc)
            └── tool/
                └── LearningToolsTest.java             # Unit tests for @Tool methods
```

---

## 3. How the Pieces Fit Together

When you send a request, it flows cleanly through 3 layers:

```text
Client (Browser / curl / Postman)
   │  GET /api/chat?message=...  or  POST /api/chat
   ▼
ChatController  (@RestController)   ── validates input & handles HTTP/JSON
   │  calls chatService.ask(message)
   ▼
ChatService     (@Service)          ── uses Spring AI ChatClient
   │  POST http://localhost:11434/api/chat
   ▼
Local Ollama    (qwen2.5-coder:3b)  ── generates and returns the AI response
```

### Key Concepts Covered in Step 1

| Concept | Where Used | What It Means |
| :--- | :--- | :--- |
| **`spring-ai-starter-model-ollama`** | `pom.xml` | Auto-configures Spring AI to talk to your local Ollama instance. |
| **`application.properties`** | `src/main/resources/` | Sets `spring.ai.ollama.base-url=http://localhost:11434` and `spring.ai.ollama.chat.options.model=qwen2.5-coder:3b`. |
| **`@SpringBootApplication`** | `SpringProjectMcpApplication.java` | Starts Spring Boot, scans components (`@Controller`, `@Service`), and applies auto-configuration. |
| **`@Service` + `ChatClient.Builder`** | `ChatService.java` | Spring injects a pre-configured `ChatClient.Builder` via the constructor; `.build()` creates the `ChatClient` used to send prompts. |
| **`@RestController`** | `ChatController.java` | Marks the class as a web controller whose methods return JSON directly. |
| **Java `record`** | `ChatRequest.java`, `ChatResponse.java` | Concise Java 17 immutable data classes for JSON request/response bodies. |

---

## 4. How to Run & Test

### Run the application

From inside the `SpringProjectMCP` folder (where `pom.xml` is):

```bash
./mvnw spring-boot:run
```
*(Or on Windows PowerShell: `.\mvnw.cmd spring-boot:run` or `mvn spring-boot:run`)*

The server starts on `http://localhost:8080`.

### Test the endpoints

1. **Health check** (open in browser or run with `curl`):
   ```bash
   curl http://localhost:8080/api/health
   ```
   Expected response:
   ```json
   {"status":"UP","provider":"Ollama (local)","model":"qwen2.5-coder:3b"}
   ```

2. **Quick GET chat** (easy to test right in your browser!):
   ```text
   http://localhost:8080/api/chat?message=Write a Java hello world example
   ```

3. **Standard POST chat** (JSON body):
   ```bash
   curl -X POST http://localhost:8080/api/chat \
     -H "Content-Type: application/json" \
     -d "{\"message\": \"Explain Spring Boot @Service in 2 sentences.\"}"
   ```

4. **Run automated tests**:
   ```bash
   ./mvnw test
   ```

---

## Step 2: System Prompts, Prompt Templates & Streaming (`Flux<String>`)

In Step 2, we build on the same `ChatService` and `ChatController` to control **how** the model behaves, inject **dynamic variables** into prompts, and **stream** tokens live.

### What Was Added

| Concept | Where Used | What It Does |
| :--- | :--- | :--- |
| **Default System Prompt** | `ChatService` constructor | Uses `chatClientBuilder.defaultSystem("...")` so the model always acts as a friendly, concise Java & Spring Boot tutor. |
| **Per-Request System Prompt** | `ChatService.askWithSystem(...)` & `POST /api/chat/system` | Overrides the default persona for a single call using `.system(systemPrompt)`. |
| **Prompt Template** | `ChatService.explainTopic(...)` & `GET /api/explain` | Uses `{topic}` and `{level}` placeholders populated safely via `.user(u -> u.text(...).param(...))`. |
| **Streaming (`Flux<String>`)** | `ChatService.stream(...)` & `GET /api/chat/stream` | Calls `.stream().content()` and returns Server-Sent Events (`text/event-stream`) token by token instead of waiting for the full reply. |

### Test the Step 2 Endpoints

1. **Custom system prompt (`POST /api/chat/system`)**:
   ```bash
   curl -X POST http://localhost:8080/api/chat/system \
     -H "Content-Type: application/json" \
     -d "{\"systemPrompt\": \"Answer in exactly 1 sentence like a senior Java architect.\", \"message\": \"What is Maven?\"}"
   ```

2. **Prompt template (`GET /api/explain`)** (works right in your browser too):
   ```text
   http://localhost:8080/api/explain?topic=Dependency+Injection&level=beginner
   ```

3. **Live streaming (`GET /api/chat/stream`)** (`-N` disables buffering in `curl` so tokens print immediately):
   ```bash
   curl -N "http://localhost:8080/api/chat/stream?message=Write+a+short+haiku+about+Java"
   ```

---

## Step 3: Structured Output (Java `record`s & Lists)

Instead of parsing raw LLM text yourself, Spring AI's `.entity(...)` converts the model's reply directly into typed Java objects!

### How It Works

1. You call `.entity(StudyGuide.class)` (or `.entity(new ParameterizedTypeReference<List<QuizQuestion>>() {})`).
2. Behind the scenes, Spring AI's `BeanOutputConverter` generates a **JSON Schema** from your Java `record` and appends formatting instructions to the prompt.
3. Ollama returns JSON matching that schema, and Spring AI deserializes it via Jackson into your Java `record` or `List`.

### What Was Added

| Concept | Where Used | What It Does |
| :--- | :--- | :--- |
| **Single Object Mapping** | `StudyGuide.java`, `ChatService.generateStudyGuide(...)`, `GET /api/study-guide` | Maps the LLM response into `StudyGuide(topic, summary, keyPoints, codeExample)` using `.entity(StudyGuide.class)`. |
| **Typed List Mapping** | `QuizQuestion.java`, `ChatService.generateQuiz(...)`, `GET /api/quiz` | Maps a JSON array into `List<QuizQuestion>` using `new ParameterizedTypeReference<>() {}`. |

### Test the Step 3 Endpoints

1. **Generate a structured study guide (`GET /api/study-guide`)**:
   ```bash
   curl "http://localhost:8080/api/study-guide?topic=Spring+Beans"
   ```
   *(Or open `http://localhost:8080/api/study-guide?topic=Spring+Beans` in your browser to see formatted JSON!)*

2. **Generate a structured quiz list (`GET /api/quiz`)**:
   ```bash
   curl "http://localhost:8080/api/quiz?topic=Java+Records&count=3"
   ```

---

## Step 4: Chat Memory (`ChatMemory` & `MessageChatMemoryAdvisor`)

By default, every LLM call is **stateless** — the model forgets what you said in the previous HTTP request. In Step 4, Spring AI manages conversation history automatically using an **Advisor**.

### How It Works

1. Spring Boot auto-configures an in-memory `ChatMemory` bean (`MessageWindowChatMemory`, keeping the most recent 20 messages per conversation).
2. `ChatService` builds a `memoryChatClient` configured with `MessageChatMemoryAdvisor.builder(chatMemory).build()`.
3. On each request, you pass a `conversationId` via `.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))`:
   - **Before calling Ollama:** the advisor loads prior messages for that `conversationId` and includes them in the prompt.
   - **After Ollama replies:** the advisor saves both your message and the assistant's reply into `ChatMemory`.
4. Stateless endpoints (`/api/chat`, `/api/study-guide`, etc.) continue using the original `chatClient` so they don't mix into your conversation history.

### What Was Added

| Concept | Where Used | What It Does |
| :--- | :--- | :--- |
| **`MessageChatMemoryAdvisor`** | `ChatService` (`memoryChatClient`) | Intercepts prompts to load and store message history per `conversationId`. |
| **Memory Chat Endpoints** | `GET` / `POST /api/memory/chat` | Sends messages within a named conversation (`?conversationId=sameer`). |
| **Inspect History** | `GET /api/memory/history` & `MemoryMessage.java` | Returns all stored `USER` and `ASSISTANT` messages for a `conversationId`. |
| **Reset Memory** | `DELETE /api/memory` | Clears stored history for a `conversationId`. |

### Test the Step 4 Endpoints

1. **Introduce yourself (`conversationId=sameer`)**:
   ```bash
   curl "http://localhost:8080/api/memory/chat?conversationId=sameer&message=Hi,+my+name+is+Sameer+and+I+am+learning+Spring+AI."
   ```
2. **Ask a follow-up in the same conversation**:
   ```bash
   curl "http://localhost:8080/api/memory/chat?conversationId=sameer&message=What+is+my+name+and+what+am+I+learning?"
   ```
   The model remembers `"Sameer"` and `"Spring AI"`!
3. **Inspect what Spring AI stored in memory**:
   ```bash
   curl "http://localhost:8080/api/memory/history?conversationId=sameer"
   ```
4. **Clear the conversation**:
   ```bash
   curl -X DELETE "http://localhost:8080/api/memory?conversationId=sameer"
   ```

---

## Step 5: Tool Calling (`@Tool` & `@ToolParam`)

LLMs only know their training data — they don't know your live system clock, your project's private data, or exact math reliably. **Tool Calling** lets the model ask your Spring Boot app to run specific Java methods (`@Tool`) and then use the return values to craft its final answer.

### How It Works

1. You annotate Java methods in a Spring `@Component` (`LearningTools`) with `@Tool(description = "...")` and parameters with `@ToolParam(description = "...")`.
2. In `ChatService.askWithTools(...)`, you attach `.tools(learningTools)` to the prompt.
3. Spring AI handles the tool-calling loop automatically:
   ```text
   User Prompt  ──▶  Ollama (qwen2.5-coder:3b)
                        │  "Call getCurrentDateTime()"
                        ▼
                     Spring AI invokes LearningTools.getCurrentDateTime()
                        │  returns "2026-12-07 16:15:00"
                        ▼
                     Ollama receives the tool result ──▶ Final Natural-Language Reply
   ```
4. Look at your Spring Boot terminal logs: each `@Tool` logs `[TOOL CALLED] ...` so you can watch the model invoke your Java code live!

### What Was Added

| Concept | Where Used | What It Does |
| :--- | :--- | :--- |
| **`@Tool` & `@ToolParam`** | `LearningTools.java` | Exposes `getCurrentDateTime()`, `getLessonInfo(stepNumber)`, and `addNumbers(a, b)` to the LLM. |
| **`.tools(learningTools)`** | `ChatService.askWithTools(...)` | Registers the Java tools with `ChatClient` for that call. |
| **Tool Chat Endpoints** | `GET` / `POST /api/tools/chat` | Endpoints that enable tool calling for a user question. |

### Test the Step 5 Endpoints

1. **Ask for the live date/time (browser or `curl`)**:
   ```bash
   curl "http://localhost:8080/api/tools/chat?message=What+is+the+current+date+and+time?"
   ```
2. **Ask for an exact calculation via `POST /api/tools/chat`**:
   ```bash
   curl -X POST http://localhost:8080/api/tools/chat \
     -H "Content-Type: application/json" \
     -d "{\"message\": \"Use your tool to add 12345 and 67890.\"}"
   ```

> **Tip on small 3B models (`qwen2.5-coder:3b`):** `ChatService.askWithTools(...)` sets `temperature=0.0` so tool calls are formatted more consistently. If `qwen2.5-coder:3b` ever prints raw JSON like `{"name": "...", "arguments": {...}}` in the reply instead of executing the tool, it means the 3B coder model omitted Ollama's `<tool_call>` tags — try a single-tool question or switch `spring.ai.ollama.chat.options.model` to `qwen2.5:3b` or `qwen2.5-coder:7b`.

---

## Step 6: MCP (Model Context Protocol) Server

In Step 5, only *your* `ChatService` could call `LearningTools`. **MCP (Model Context Protocol)** turns your Spring Boot app into a standard **MCP Server** so *any* MCP-compatible AI client (IDEs, Claude Desktop, MCP Inspector, or another Spring AI app) can discover and call your Java `@Tool` methods over HTTP/SSE!

### How It Works

1. Adding `spring-ai-starter-mcp-server-webmvc` in `pom.xml` automatically exposes an MCP SSE endpoint at `http://localhost:8080/sse` and a message endpoint at `/mcp/message`.
2. `McpServerConfig` exposes a `ToolCallbackProvider` bean built with `MethodToolCallbackProvider.builder().toolObjects(learningTools).build()`.
3. Spring AI inspects `@Tool` and `@ToolParam` on `LearningTools` and publishes their names, descriptions, and JSON schemas to any connected MCP client.

### What Was Added

| Concept | Where Used | What It Does |
| :--- | :--- | :--- |
| **`spring-ai-starter-mcp-server-webmvc`** | `pom.xml` | Auto-configures the HTTP/SSE MCP Server inside Spring WebMVC. |
| **`MethodToolCallbackProvider`** | `McpServerConfig.java` | Exposes `LearningTools` (`getCurrentDateTime`, `getLessonInfo`, `addNumbers`) to MCP clients. |
| **`spring.ai.mcp.server.*`** | `application.properties` | Sets the MCP server name (`spring-project-mcp-server`) and version (`1.0.0`). |

### Test the Step 6 MCP Server

1. **Start your Spring Boot app**:
   ```bash
   ./mvnw spring-boot:run
   ```
2. **Quick SSE handshake check (`curl`)**:
   ```bash
   curl -N http://localhost:8080/sse
   ```
   You should immediately receive an MCP session event like:
   ```text
   event:endpoint
   data:/mcp/message?sessionId=...
   ```
3. **Interactive testing with MCP Inspector** (requires Node.js):
   ```bash
   npx @modelcontextprotocol/inspector
   ```
   In the Inspector UI, choose **SSE** transport, enter `http://localhost:8080/sse`, click **Connect**, then go to **Tools** -> **List Tools** and invoke `getCurrentDateTime`, `getLessonInfo`, or `addNumbers`!

---

## 5. Learning Roadmap (Building on This Project)

Because this project separates **Controller**, **Service**, and **DTOs**, we can easily add new capabilities in future steps without rewriting everything:

- **Step 1 (Done):** Local Ollama (`qwen2.5-coder:3b`) + basic `ChatClient` REST API.
- **Step 2 (Done):** System Prompts, Prompt Templates, & Streaming responses (`Flux<String>`).
- **Step 3 (Done):** Structured Output (mapping LLM replies directly into Java `record`s).
- **Step 4 (Done):** Chat Memory (`ChatMemory` / Advisors) so the model remembers conversation history.
- **Step 5 (Done):** Tool Calling (`@Tool`) so the LLM can invoke your Java methods.
- **Step 6 (Current):** MCP (Model Context Protocol) integration — exposing your Java `@Tool`s as an MCP Server!
