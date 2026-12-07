package com.LearnSpring.SpringProjectMCP.service;

import com.LearnSpring.SpringProjectMCP.dto.QuizQuestion;
import com.LearnSpring.SpringProjectMCP.dto.StudyGuide;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * Service layer responsible for talking to the local Ollama LLM via Spring AI's
 * ChatClient.
 */
@Service
public class ChatService {

    private final ChatClient chatClient;

    // Step 2: Set a default system prompt (persona/instructions) applied to every
    // request unless overridden.
    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem(
                        "You are a friendly, concise Java and Spring Boot tutor. Keep answers clear and practical.")
                .build();
    }

    /**
     * Step 1: Sends a simple prompt using the default system prompt and waits for
     * the full reply.
     */
    public String ask(String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    /**
     * Step 2a: Overrides the default system prompt for a single request.
     */
    public String askWithSystem(String systemPrompt, String message) {
        return chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .call()
                .content();
    }

    /**
     * Step 2b: Uses a prompt template with {placeholders} filled safely via
     * .param(...).
     */
    public String explainTopic(String topic, String level) {
        return chatClient.prompt()
                .user(u -> u.text("Explain {topic} for a {level} Java developer in 3 short bullet points.")
                        .param("topic", topic)
                        .param("level", level))
                .call()
                .content();
    }

    /**
     * Step 2c: Streams tokens incrementally as a Reactor Flux<String> instead of
     * waiting for the full response.
     */
    public Flux<String> stream(String message) {
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }

    /**
     * Step 3a: Maps the LLM response directly into a single Java record using
     * .entity(StudyGuide.class).
     */
    public StudyGuide generateStudyGuide(String topic) {
        return chatClient.prompt()
                .user(u -> u.text("Create a concise Java/Spring Boot study guide for {topic}.")
                        .param("topic", topic))
                .call()
                .entity(StudyGuide.class);
    }

    /**
     * Step 3b: Maps the LLM response into a typed List<QuizQuestion> using
     * ParameterizedTypeReference.
     */
    public List<QuizQuestion> generateQuiz(String topic, int count) {
        return chatClient.prompt()
                .user(u -> u.text("Generate {count} short multiple-choice quiz questions about {topic}.")
                        .param("count", count)
                        .param("topic", topic))
                .call()
                .entity(new ParameterizedTypeReference<>() {
                });
    }
}
