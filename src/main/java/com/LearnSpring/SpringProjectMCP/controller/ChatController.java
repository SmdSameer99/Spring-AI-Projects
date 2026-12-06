package com.LearnSpring.SpringProjectMCP.controller;

import com.LearnSpring.SpringProjectMCP.dto.ChatRequest;
import com.LearnSpring.SpringProjectMCP.dto.ChatResponse;
import com.LearnSpring.SpringProjectMCP.service.ChatService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST Controller exposing simple HTTP endpoints to interact with the local Ollama model.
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
                "model", modelName
        );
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
}

