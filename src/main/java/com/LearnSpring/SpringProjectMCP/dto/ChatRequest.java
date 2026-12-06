package com.LearnSpring.SpringProjectMCP.dto;

/**
 * Request payload for POST /api/chat.
 * Java 'record' gives us an immutable data class with constructor, getter (message()), equals, and toString.
 */
public record ChatRequest(String message) {
}

