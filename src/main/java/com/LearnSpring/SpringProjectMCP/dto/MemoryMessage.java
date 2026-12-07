package com.LearnSpring.SpringProjectMCP.dto;

/**
 * Step 4: Represents a stored message in a conversation's chat memory.
 */
public record MemoryMessage(String role, String content) {
}

