package com.LearnSpring.SpringProjectMCP.dto;

/**
 * Request payload for POST /api/chat/system where the caller supplies a custom system prompt.
 */
public record SystemChatRequest(String systemPrompt, String message) {
}

