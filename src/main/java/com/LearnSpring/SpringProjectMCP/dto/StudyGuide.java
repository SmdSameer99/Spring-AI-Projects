package com.LearnSpring.SpringProjectMCP.dto;

import java.util.List;

/**
 * Step 3a: Structured output target — Spring AI instructs the LLM to return JSON
 * matching these fields and automatically deserializes it into this Java record.
 */
public record StudyGuide(
        String topic,
        String summary,
        List<String> keyPoints,
        String codeExample
) {
}

