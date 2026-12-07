package com.LearnSpring.SpringProjectMCP.controller;

import com.LearnSpring.SpringProjectMCP.dto.MemoryMessage;
import com.LearnSpring.SpringProjectMCP.dto.QuizQuestion;
import com.LearnSpring.SpringProjectMCP.dto.StudyGuide;
import com.LearnSpring.SpringProjectMCP.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @Value("${spring.ai.ollama.chat.options.model}")
    private String modelName;

    @Test
    void healthReturnsConfiguredModel() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.model").value(modelName));
    }

    @Test
    void chatGetReturnsReply() throws Exception {
        when(chatService.ask("Hi")).thenReturn("Hello from " + modelName + "!");

        mockMvc.perform(get("/api/chat").param("message", "Hi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value(modelName))
                .andExpect(jsonPath("$.reply").value("Hello from " + modelName + "!"));
    }

    @Test
    void chatPostReturnsReply() throws Exception {
        when(chatService.ask("Say hi")).thenReturn("Hi there!");

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Say hi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value(modelName))
                .andExpect(jsonPath("$.reply").value("Hi there!"));
    }

    @Test
    void chatPostRejectsBlankMessage() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void chatWithSystemReturnsReply() throws Exception {
        when(chatService.askWithSystem("Be brief.", "What is Java?"))
                .thenReturn("A programming language.");

        mockMvc.perform(post("/api/chat/system")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"systemPrompt\":\"Be brief.\",\"message\":\"What is Java?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value(modelName))
                .andExpect(jsonPath("$.reply").value("A programming language."));
    }

    @Test
    void chatWithSystemRejectsBlankSystemPrompt() throws Exception {
        mockMvc.perform(post("/api/chat/system")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"systemPrompt\":\" \",\"message\":\"Hi\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void explainReturnsTemplatedReply() throws Exception {
        when(chatService.explainTopic("Records", "beginner"))
                .thenReturn("- Concise data classes");

        mockMvc.perform(get("/api/explain")
                        .param("topic", "Records")
                        .param("level", "beginner"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value(modelName))
                .andExpect(jsonPath("$.reply").value("- Concise data classes"));
    }

    @Test
    void chatStreamReturnsTextEventStream() throws Exception {
        when(chatService.stream("Hi")).thenReturn(Flux.just("Hello ", "world"));

        mockMvc.perform(get("/api/chat/stream").param("message", "Hi"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM));
    }

    @Test
    void studyGuideReturnsStructuredJson() throws Exception {
        StudyGuide guide = new StudyGuide(
                "Spring Beans",
                "Objects managed by the Spring IoC container.",
                List.of("Created by Spring", "Singleton by default"),
                "@Bean public MyBean myBean() { return new MyBean(); }"
        );
        when(chatService.generateStudyGuide("Spring Beans")).thenReturn(guide);

        mockMvc.perform(get("/api/study-guide").param("topic", "Spring Beans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topic").value("Spring Beans"))
                .andExpect(jsonPath("$.keyPoints[0]").value("Created by Spring"));
    }

    @Test
    void quizReturnsStructuredListAndValidatesCount() throws Exception {
        List<QuizQuestion> questions = List.of(
                new QuizQuestion("What is a Java record?", List.of("A", "B"), "A")
        );
        when(chatService.generateQuiz("Java Records", 1)).thenReturn(questions);

        mockMvc.perform(get("/api/quiz").param("topic", "Java Records").param("count", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question").value("What is a Java record?"))
                .andExpect(jsonPath("$[0].correctAnswer").value("A"));

        mockMvc.perform(get("/api/quiz").param("topic", "Java Records").param("count", "99"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void memoryChatGetAndPostReturnReply() throws Exception {
        when(chatService.chatWithMemory("sameer", "My name is Sameer"))
                .thenReturn("Nice to meet you, Sameer!");

        mockMvc.perform(get("/api/memory/chat")
                        .param("conversationId", "sameer")
                        .param("message", "My name is Sameer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value(modelName))
                .andExpect(jsonPath("$.reply").value("Nice to meet you, Sameer!"));

        mockMvc.perform(post("/api/memory/chat")
                        .param("conversationId", "sameer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"My name is Sameer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("Nice to meet you, Sameer!"));
    }

    @Test
    void memoryHistoryAndClearWork() throws Exception {
        when(chatService.getConversationHistory("sameer"))
                .thenReturn(List.of(new MemoryMessage("USER", "Hi"), new MemoryMessage("ASSISTANT", "Hello!")));

        mockMvc.perform(get("/api/memory/history").param("conversationId", "sameer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("USER"))
                .andExpect(jsonPath("$[1].content").value("Hello!"));

        mockMvc.perform(delete("/api/memory").param("conversationId", "sameer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cleared").value("sameer"));

        verify(chatService).clearConversation("sameer");
    }

    @Test
    void toolsChatGetAndPostReturnReplyAndValidateBlank() throws Exception {
        when(chatService.askWithTools("What time is it?")).thenReturn("It is 2026-12-07 16:15:00.");

        mockMvc.perform(get("/api/tools/chat").param("message", "What time is it?"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value(modelName))
                .andExpect(jsonPath("$.reply").value("It is 2026-12-07 16:15:00."));

        mockMvc.perform(post("/api/tools/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"What time is it?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("It is 2026-12-07 16:15:00."));

        mockMvc.perform(post("/api/tools/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"   \"}"))
                .andExpect(status().isBadRequest());
    }
}
