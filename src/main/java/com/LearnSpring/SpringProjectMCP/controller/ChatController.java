package com.LearnSpring.SpringProjectMCP.controller;

import com.LearnSpring.SpringProjectMCP.dto.ChatRequest;
import com.LearnSpring.SpringProjectMCP.dto.ChatResponse;
import com.LearnSpring.SpringProjectMCP.dto.MemoryMessage;
import com.LearnSpring.SpringProjectMCP.dto.QuizQuestion;
import com.LearnSpring.SpringProjectMCP.dto.StudyGuide;
import com.LearnSpring.SpringProjectMCP.dto.SystemChatRequest;
import com.LearnSpring.SpringProjectMCP.service.ChatService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * REST Controller exposing simple HTTP endpoints to interact with the local
 * Ollama model.
 */
@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;
    private final String modelName;

    public ChatController(
            ChatService chatService,
            @Value("${spring.ai.ollama.chat.options.model}") String modelName) {
        this.chatService = chatService;
        this.modelName = modelName;
    }

    /**
     * Quick check to verify the Spring Boot app is up and see the active model.
     * Example: GET http://localhost:8080/api/health
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "provider", "Ollama (local)",
                "model", modelName);
    }

    /**
     * Simple GET endpoint — easy to test directly in a browser or curl.
     * Example: GET http://localhost:8080/api/chat?message=Write+hello+world+in+Java
     */
    @GetMapping("/chat")
    public ResponseEntity<ChatResponse> chatGet(
            @RequestParam(defaultValue = "Say hello and introduce yourself in one sentence.") String message) {
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String reply = chatService.ask(message);
        return ResponseEntity.ok(new ChatResponse(modelName, reply));
    }

    /**
     * Standard POST endpoint accepting a JSON body: {"message": "..."}
     * Example: POST http://localhost:8080/api/chat
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chatPost(@RequestBody ChatRequest request) {
        if (request == null || request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String reply = chatService.ask(request.message());
        return ResponseEntity.ok(new ChatResponse(modelName, reply));
    }

    /**
     * Step 2a: Override the default system prompt per request.
     * Example: POST http://localhost:8080/api/chat/system
     * Body: {"systemPrompt": "Reply only in pirate speak.", "message": "What is
     * Maven?"}
     */
    @PostMapping("/chat/system")
    public ResponseEntity<ChatResponse> chatWithSystem(@RequestBody SystemChatRequest request) {
        if (request == null
                || request.systemPrompt() == null || request.systemPrompt().isBlank()
                || request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String reply = chatService.askWithSystem(request.systemPrompt(), request.message());
        return ResponseEntity.ok(new ChatResponse(modelName, reply));
    }

    /**
     * Step 2b: Prompt template endpoint filling {topic} and {level} placeholders.
     * Example: GET
     * http://localhost:8080/api/explain?topic=Dependency+Injection&level=beginner
     */
    @GetMapping("/explain")
    public ResponseEntity<ChatResponse> explain(
            @RequestParam(defaultValue = "Spring Boot") String topic,
            @RequestParam(defaultValue = "beginner") String level) {
        if (topic.isBlank() || level.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String reply = chatService.explainTopic(topic, level);
        return ResponseEntity.ok(new ChatResponse(modelName, reply));
    }

    /**
     * Step 2c: Streams the AI response token-by-token using Server-Sent Events
     * (SSE).
     * Example: GET
     * http://localhost:8080/api/chat/stream?message=Write+a+haiku+about+Java
     */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(
            @RequestParam(defaultValue = "Write a short haiku about Java.") String message) {
        return chatService.stream(message);
    }

    /**
     * Step 3a: Returns a structured StudyGuide JSON object mapped directly from the
     * LLM response.
     * Example: GET http://localhost:8080/api/study-guide?topic=Spring+Beans
     */
    @GetMapping("/study-guide")
    public ResponseEntity<StudyGuide> studyGuide(@RequestParam(defaultValue = "Spring Beans") String topic) {
        if (topic.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(chatService.generateStudyGuide(topic));
    }

    /**
     * Step 3b: Returns a typed JSON array of QuizQuestion objects.
     * Example: GET http://localhost:8080/api/quiz?topic=Java+Records&count=3
     */
    @GetMapping("/quiz")
    public ResponseEntity<List<QuizQuestion>> quiz(
            @RequestParam(defaultValue = "Java Records") String topic,
            @RequestParam(defaultValue = "3") int count) {
        if (topic.isBlank() || count < 1 || count > 10) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(chatService.generateQuiz(topic, count));
    }

    /**
     * Step 4a (GET): Chat with memory — pass the same conversationId across requests
     * so the model remembers previous messages.
     * Example: GET http://localhost:8080/api/memory/chat?conversationId=sameer&message=My+name+is+Sameer
     */
    @GetMapping("/memory/chat")
    public ResponseEntity<ChatResponse> memoryChatGet(
            @RequestParam(defaultValue = "default") String conversationId,
            @RequestParam String message) {
        if (conversationId.isBlank() || message.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String reply = chatService.chatWithMemory(conversationId, message);
        return ResponseEntity.ok(new ChatResponse(modelName, reply));
    }

    /**
     * Step 4a (POST): Chat with memory using a JSON body {"message": "..."}.
     * Example: POST http://localhost:8080/api/memory/chat?conversationId=sameer
     */
    @PostMapping("/memory/chat")
    public ResponseEntity<ChatResponse> memoryChatPost(
            @RequestParam(defaultValue = "default") String conversationId,
            @RequestBody ChatRequest request) {
        if (conversationId.isBlank() || request == null
                || request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String reply = chatService.chatWithMemory(conversationId, request.message());
        return ResponseEntity.ok(new ChatResponse(modelName, reply));
    }

    /**
     * Step 4b: Inspect the remembered messages stored for a conversationId.
     * Example: GET http://localhost:8080/api/memory/history?conversationId=sameer
     */
    @GetMapping("/memory/history")
    public ResponseEntity<List<MemoryMessage>> memoryHistory(
            @RequestParam(defaultValue = "default") String conversationId) {
        if (conversationId.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(chatService.getConversationHistory(conversationId));
    }

    /**
     * Step 4c: Clear memory for a conversationId.
     * Example: DELETE http://localhost:8080/api/memory?conversationId=sameer
     */
    @DeleteMapping("/memory")
    public ResponseEntity<Map<String, String>> clearMemory(
            @RequestParam(defaultValue = "default") String conversationId) {
        if (conversationId.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        chatService.clearConversation(conversationId);
        return ResponseEntity.ok(Map.of("cleared", conversationId));
    }

    /**
     * Step 5 (GET): Chat with Java @Tool calling enabled.
     * Example: GET http://localhost:8080/api/tools/chat?message=What+is+the+current+date+and+time?
     */
    @GetMapping("/tools/chat")
    public ResponseEntity<ChatResponse> toolsChatGet(
            @RequestParam(defaultValue = "What is the current date and time?") String message) {
        if (message.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(new ChatResponse(modelName, chatService.askWithTools(message)));
    }

    /**
     * Step 5 (POST): Chat with Java @Tool calling enabled using a JSON body {"message": "..."}.
     * Example: POST http://localhost:8080/api/tools/chat
     */
    @PostMapping("/tools/chat")
    public ResponseEntity<ChatResponse> toolsChatPost(@RequestBody ChatRequest request) {
        if (request == null || request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(new ChatResponse(modelName, chatService.askWithTools(request.message())));
    }
}
