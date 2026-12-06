package com.LearnSpring.SpringProjectMCP.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Service layer responsible for talking to the local Ollama LLM via Spring AI's ChatClient.
 */
@Service
public class ChatService {

    private final ChatClient chatClient;

    // Spring Boot auto-configures ChatClient.Builder backed by Ollama (from application.properties).
    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * Sends a prompt to the configured Ollama model and returns the text response.
     */
    public String ask(String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}

