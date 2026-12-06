package com.LearnSpring.SpringProjectMCP.controller;

import com.LearnSpring.SpringProjectMCP.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
}

