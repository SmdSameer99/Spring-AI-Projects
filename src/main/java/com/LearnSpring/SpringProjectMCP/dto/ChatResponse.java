package com.LearnSpring.SpringProjectMCP.dto;

/**
 * Response payload returned by the chat API.
 */
public record ChatResponse(String model, String reply) {
}

