package com.LearnSpring.SpringProjectMCP.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Step 5: Java methods exposed as @Tool functions that the local Ollama LLM can invoke
 * when it needs live data, project-specific info, or exact calculations.
 */
@Component
public class LearningTools {

    private static final Logger log = LoggerFactory.getLogger(LearningTools.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final Map<Integer, String> LESSON_STEPS = Map.of(
            1, "Step 1: Local Ollama (qwen2.5-coder:3b) + basic ChatClient REST API",
            2, "Step 2: System Prompts, Prompt Templates, & Streaming responses (Flux<String>)",
            3, "Step 3: Structured Output (mapping LLM replies directly into Java records)",
            4, "Step 4: Chat Memory (ChatMemory & MessageChatMemoryAdvisor)",
            5, "Step 5: Tool Calling (@Tool) so the LLM can invoke your Java methods",
            6, "Step 6: MCP (Model Context Protocol) integration with Spring AI"
    );

    @Tool(description = "Get the current local date and time on the user's machine.")
    public String getCurrentDateTime() {
        String now = LocalDateTime.now().format(FORMATTER);
        log.info("[TOOL CALLED] getCurrentDateTime -> {}", now);
        return now;
    }

    @Tool(description = "Look up what a specific step number (1 to 6) covers in this Spring AI learning project.")
    public String getLessonInfo(
            @ToolParam(description = "The lesson step number between 1 and 6") int stepNumber) {
        String info = LESSON_STEPS.getOrDefault(
                stepNumber,
                "Unknown step " + stepNumber + ". Valid steps are 1 through 6."
        );
        log.info("[TOOL CALLED] getLessonInfo({}) -> {}", stepNumber, info);
        return info;
    }

    @Tool(description = "Add two integers accurately and return their sum.")
    public int addNumbers(
            @ToolParam(description = "First integer") int a,
            @ToolParam(description = "Second integer") int b) {
        int sum = a + b;
        log.info("[TOOL CALLED] addNumbers({}, {}) -> {}", a, b, sum);
        return sum;
    }
}

