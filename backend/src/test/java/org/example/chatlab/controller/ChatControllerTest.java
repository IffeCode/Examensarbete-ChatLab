package org.example.chatlab.controller;

import org.example.chatlab.entity.Conversation;
import org.example.chatlab.entity.Message;
import org.example.chatlab.provider.AIProvider;
import org.example.chatlab.provider.AIProviderFactory;
import org.example.chatlab.service.ConversationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConversationService conversationService;

    @MockitoBean
    private AIProviderFactory providerFactory;

    @MockitoBean
    private AIProvider aiProvider;

    @Test
    void shouldSaveUserMessageAndAiResponseToConversation() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Chat test");

        // Förbereder ett simulerat AI-svar
        when(providerFactory.getProvider("groq")).thenReturn(aiProvider);
        when(aiProvider.generateResponse("Hello ChatLab"))
                .thenReturn("Hello! How can I help you?");
        when(aiProvider.getProviderName()).thenReturn("groq");
        when(aiProvider.getModelName()).thenReturn("openai/gpt-oss-20b");

        // Förbereder requesten med konversations-ID
        String requestBody = """
                {
                    "message": "Hello ChatLab",
                    "provider": "groq",
                    "conversationId": %d
                }
                """.formatted(conversation.getId());

        // Act - skickar meddelandet till ChatController
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                // Assert - kontrollerar AI-svaret
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response")
                        .value("Hello! How can I help you?"))
                .andExpect(jsonPath("$.provider").value("groq"))
                .andExpect(jsonPath("$.model")
                        .value("openai/gpt-oss-20b"));

        // Hämtar meddelandena från databasen
        List<Message> messages =
                conversationService.getMessages(conversation.getId());

        // Kontrollerar att både användarens meddelande och AI-svaret sparades
        assertEquals(2, messages.size());

        assertEquals("user", messages.get(0).getRole());
        assertEquals("Hello ChatLab", messages.get(0).getContent());

        assertEquals("assistant", messages.get(1).getRole());
        assertEquals("Hello! How can I help you?",
                messages.get(1).getContent());

        assertEquals("groq", messages.get(1).getProvider());
        assertEquals("openai/gpt-oss-20b", messages.get(1).getModel());

        // Kontrollerar att båda meddelandena tillhör rätt konversation
        assertEquals(conversation.getId(),
                messages.get(0).getConversation().getId());

        assertEquals(conversation.getId(),
                messages.get(1).getConversation().getId());
    }
}