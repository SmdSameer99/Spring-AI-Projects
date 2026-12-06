package com.LearnSpring.SpringProjectMCP.controller;

import com.LearnSpring.SpringProjectMCP.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import reactor.core.publisher.Flux;

import static org.mockito.Mockito.when;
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

    @Test
    void healthReturnsConfiguredModel() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.model").value("qwen2.5-coder:3b"));
    }

    @Test
    void chatGetReturnsReply() throws Exception {
        when(chatService.ask("Hi")).thenReturn("Hello from qwen2.5-coder:3b!");

        mockMvc.perform(get("/api/chat").param("message", "Hi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("qwen2.5-coder:3b"))
                .andExpect(jsonPath("$.reply").value("Hello from qwen2.5-coder:3b!"));
    }

    @Test
    void chatPostReturnsReply() throws Exception {
        when(chatService.ask("Say hi")).thenReturn("Hi there!");

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Say hi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("qwen2.5-coder:3b"))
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
                .andExpect(jsonPath("$.model").value("qwen2.5-coder:3b"))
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
                .andExpect(jsonPath("$.model").value("qwen2.5-coder:3b"))
                .andExpect(jsonPath("$.reply").value("- Concise data classes"));
    }

    @Test
    void chatStreamReturnsTextEventStream() throws Exception {
        when(chatService.stream("Hi")).thenReturn(Flux.just("Hello ", "world"));

        mockMvc.perform(get("/api/chat/stream").param("message", "Hi"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM));
    }
}
