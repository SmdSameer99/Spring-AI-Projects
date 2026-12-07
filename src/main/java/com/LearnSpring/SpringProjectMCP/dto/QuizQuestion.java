package com.LearnSpring.SpringProjectMCP.dto;

import java.util.List;

/**
 * Step 3b: Represents a single quiz question returned in a structured List<QuizQuestion>.
 */
public record QuizQuestion(
        String question,
        List<String> options,
        String correctAnswer
) {
}

