# Spring-AI-Projects

Spring-AI-Projects is a Java-based Spring Boot application demonstrating how to build practical AI-powered features using Spring AI and a local Ollama model. It covers chat interactions, streaming responses, structured output, conversation memory, tool calling, and Model Context Protocol (MCP) integration.

[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.5-brightgreen)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-1.0.2-blue)](https://spring.io/projects/spring-ai)
[![Ollama](https://img.shields.io/badge/Ollama-Local%20LLM-black)](https://ollama.com/)
[![MCP](https://img.shields.io/badge/MCP-Server-purple)](https://modelcontextprotocol.io/)
[![Maven](https://img.shields.io/badge/Maven-3.9.12-red)](https://maven.apache.org/)

## Overview

This project provides a hands-on implementation of modern Spring AI capabilities through REST APIs. It connects Spring Boot to locally hosted LLMs, enabling interactive conversations, real-time token streaming, typed AI responses, persistent conversation sessions, and AI-executable Java tools.

The application is designed as a progressive learning project, moving from basic LLM integration to MCP server implementation.

## Key Features

- Local Ollama integration using Spring AI
- REST endpoints for chat, prompt templates, and system prompts
- Server-Sent Events for streaming responses
- Structured JSON generation using Java records
- Typed quiz generation using `ParameterizedTypeReference`
- Conversation memory through `ChatMemory`
- Java tool calling using `@Tool` and `@ToolParam`
- MCP server integration for external AI clients
- Unit and controller testing with Spring Boot Test
- Maven Wrapper support
- Input validation for chat and API parameters

## Technologies Used

- Java 17
- Spring Boot 3.5.5
- Spring AI 1.0.2
- Spring Web
- Ollama
- Project Reactor
- Lombok
- Maven
- JUnit 5
- MockMvc
- Model Context Protocol

## Architecture

```text
Client
  |
  | HTTP Request
  v
ChatController
  |
  | Calls business methods
  v
ChatService
  |
  | Spring AI ChatClient
  v
Local Ollama Server
```

### Application Flow

1. REST requests enter through `ChatController`.
2. `ChatController` validates parameters and request bodies.
3. `ChatService` creates prompts and communicates with Ollama.
4. Spring AI manages model interaction, streaming, memory, and structured output.
5. `LearningTools` exposes Java methods that Ollama can invoke.
6. `McpServerConfig` publishes those tools to MCP-compatible clients.

## Project Structure

```text
src/
├── main/
│   ├── java/com/LearnSpring/SpringProjectMCP/
│   │   ├── config/
│   │   │   └── McpServerConfig.java
│   │   ├── controller/
│   │   │   └── ChatController.java
│   │   ├── dto/
│   │   │   ├── ChatRequest.java
│   │   │   ├── ChatResponse.java
│   │   │   ├── MemoryMessage.java
│   │   │   ├── QuizQuestion.java
│   │   │   ├── StudyGuide.java
│   │   │   └── SystemChatRequest.java
│   │   ├── service/
│   │   │   └── ChatService.java
│   │   ├── tool/
│   │   │   └── LearningTools.java
│   │   └── SpringProjectMcpApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/LearnSpring/SpringProjectMCP/
```

## Spring AI Features Implemented

### 1. Basic Chat

Supports chat requests using both `GET` and `POST` HTTP methods.

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\":\"Explain Spring dependency injection in two sentences.\"}"
```

### 2. System Prompts

Allows callers to override the default AI persona for an individual request.

```bash
curl -X POST http://localhost:8080/api/chat/system \
  -H "Content-Type: application/json" \
  -d "{\"systemPrompt\":\"Answer like a senior Java architect.\",\"message\":\"What is Maven?\"}"
```

### 3. Prompt Templates

Uses dynamic placeholders for topic and experience level.

```text
http://localhost:8080/api/explain?topic=Dependency+Injection&level=beginner
```

### 4. Streaming Responses

Streams model-generated tokens incrementally using Reactor `Flux<String>` and Server-Sent Events.

```bash
curl -N "http://localhost:8080/api/chat/stream?message=Write+a+haiku+about+Java"
```

### 5. Structured Output

Maps model responses directly into Java objects:

- `StudyGuide`
- `List<QuizQuestion>`

```text
http://localhost:8080/api/study-guide?topic=Spring+Beans
```

```text
http://localhost:8080/api/quiz?topic=Java+Records&count=3
```

### 6. Conversation Memory

Uses `MessageChatMemoryAdvisor` to preserve messages for separate conversation IDs.

```bash
curl "http://localhost:8080/api/memory/chat?conversationId=sameer&message=My+name+is+Sameer"
curl "http://localhost:8080/api/memory/chat?conversationId=sameer&message=What+is+my+name?"
curl "http://localhost:8080/api/memory/history?conversationId=sameer"
curl -X DELETE "http://localhost:8080/api/memory?conversationId=sameer"
```

### 7. Java Tool Calling

`LearningTools` exposes methods that the AI can invoke:

- `getCurrentDateTime()`
- `getLessonInfo(int stepNumber)`
- `addNumbers(int a, int b)`

```bash
curl "http://localhost:8080/api/tools/chat?message=What+is+the+current+date+and+time?"
```

### 8. MCP Server

The application publishes `LearningTools` through an MCP WebMVC server with SSE transport.

```text
MCP SSE Endpoint: http://localhost:8080/sse
Server Name: spring-project-mcp-server
Server Version: 1.0.0
```

## Prerequisites

- JDK 17 or later
- Maven 3.9+
- Ollama
- One supported Ollama model

## Ollama Setup

Install Ollama, then pull the configured model:

```bash
ollama pull nemotron-3-nano:4b
ollama serve
ollama list
```

The application is currently configured to use:

```properties
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=nemotron-3-nano:4b
spring.ai.ollama.chat.options.temperature=0.0
```

Alternative models can be enabled by updating `application.properties`.

## Running the Application

### Clone the Repository

```bash
git clone https://github.com/SmdSameer99/Spring-AI-Projects.git
cd Spring-AI-Projects
```

### Linux or macOS

```bash
./mvnw spring-boot:run
```

### Windows

```powershell
.\mvnw.cmd spring-boot:run
```

The application will start at:

```text
http://localhost:8080
``>

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/health` | Returns application and model status |
| `GET`, `POST` | `/api/chat` | Sends a prompt to the model |
| `POST` | `/api/chat/system` | Uses a custom system prompt |
| `GET` | `/api/explain` | Generates topic explanations |
| `GET` | `/api/chat/stream` | Streams response tokens |
| `GET` | `/api/study-guide` | Generates structured study guides |
| `GET` | `/api/quiz` | Generates typed quiz questions |
| `GET`, `POST` | `/api/memory/chat` | Chats using conversation memory |
| `GET` | `/api/memory/history` | Retrieves conversation history |
| `DELETE` | `/api/memory` | Clears conversation memory |
| `GET`, `POST` | `/api/tools/chat` | Enables Java tool calling |
| `GET` | `/sse` | Provides the MCP SSE endpoint |

## Testing

Run the complete test suite:

```bash
./mvnw test
```

The test structure includes:

- Spring application context tests
- REST controller tests using MockMvc
- Java tool unit tests
- MCP tool callback provider tests

## Resume Highlights

- Developed a Spring Boot REST application integrating locally hosted LLMs with Spring AI and Ollama.
- Implemented streaming AI responses with Reactor `Flux<String>` and Server-Sent Events.
- Converted AI-generated content into strongly typed Java records and collections.
- Built multi-conversation chat memory using `MessageChatMemoryAdvisor`.
- Designed `@Tool` Java functions that allow LLMs to execute application operations.
- Exposed application tools over the Model Context Protocol for external MCP clients.
- Applied layered architecture using controllers, services, DTO records, configuration, and tools.
- Added unit and web-layer tests using JUnit and MockMvc.

## Future Improvements

- Add persistent vector or database-backed conversation storage
- Integrate retrieval-augmented generation
- Add authentication and authorization
- Dockerize Ollama and Spring Boot services
- Add OpenAPI documentation
- Add CI/CD workflows
- Add observability with metrics and distributed tracing
- Support multiple LLM providers

## Author

**Sameer**

GitHub: [SmdSameer99](https://github.com/SmdSameer99)
