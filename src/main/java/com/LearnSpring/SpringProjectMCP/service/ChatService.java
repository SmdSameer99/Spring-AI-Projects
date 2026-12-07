package com.LearnSpring.SpringProjectMCP.service;

import com.LearnSpring.SpringProjectMCP.dto.MemoryMessage;
import com.LearnSpring.SpringProjectMCP.dto.QuizQuestion;
import com.LearnSpring.SpringProjectMCP.dto.StudyGuide;
import com.LearnSpring.SpringProjectMCP.tool.LearningTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.ollama.api.OllamaOptions;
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

    private static final String DEFAULT_SYSTEM_PROMPT =
            "You are a friendly, concise Java and Spring Boot tutor. Keep answers clear and practical.";

    private final ChatClient chatClient;
    private final ChatClient memoryChatClient;
    private final ChatMemory chatMemory;
    private final LearningTools learningTools;

    // Step 2: Set a default system prompt on the stateless ChatClient.
    // Step 4: Build a second ChatClient with MessageChatMemoryAdvisor so stateful conversations
    // remember history without polluting stateless endpoints (/api/chat, /api/study-guide, etc.).
    public ChatService(
            ChatClient.Builder chatClientBuilder,
            ChatMemory chatMemory,
            LearningTools learningTools) {
        this.chatMemory = chatMemory;
        this.learningTools = learningTools;
        this.chatClient = chatClientBuilder.clone()
                .defaultSystem(DEFAULT_SYSTEM_PROMPT)
                .build();
        this.memoryChatClient = chatClientBuilder.clone()
                .defaultSystem(DEFAULT_SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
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

    /**
     * Step 4a: Remembers prior messages for the given conversationId using MessageChatMemoryAdvisor.
     */
    public String chatWithMemory(String conversationId, String message) {
        return memoryChatClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();
    }

    /**
     * Step 4b: Reads the messages currently stored in ChatMemory for a conversation.
     */
    public List<MemoryMessage> getConversationHistory(String conversationId) {
        return chatMemory.get(conversationId).stream()
                .map(msg -> new MemoryMessage(msg.getMessageType().name(), msg.getText()))
                .toList();
    }

    /**
     * Step 4c: Clears all remembered messages for a conversation.
     */
    public void clearConversation(String conversationId) {
        chatMemory.clear(conversationId);
    }

    /**
     * Step 5: Lets the LLM decide when to invoke Java @Tool methods on LearningTools.
     * Uses temperature=0.0 so smaller local models format tool calls deterministically.
     */
    public String askWithTools(String message) {
        return chatClient.prompt()
                .system("You are a helpful assistant. Use the provided tools whenever the user asks for the current date/time, lesson step info, or integer addition.")
                .user(message)
                .options(OllamaOptions.builder().temperature(0.0).build())
                .tools(learningTools)
                .call()
                .content();
    }
}
