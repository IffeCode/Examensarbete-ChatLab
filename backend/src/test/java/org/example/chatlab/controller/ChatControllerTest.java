package org.example.chatlab.controller;

import org.example.chatlab.dto.ChatRequest;
import org.example.chatlab.dto.ChatResponse;
import org.example.chatlab.provider.AIProvider;
import org.example.chatlab.provider.AIProviderFactory;
import org.example.chatlab.service.ConversationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ChatControllerTest {

    private MockMvc mockMvc;
    private AIProviderFactory providerFactory;
    private ConversationService conversationService;
    private AIProvider aiProvider;

    @BeforeEach
    void setUp() {
        providerFactory = mock(AIProviderFactory.class);
        conversationService = mock(ConversationService.class);
        aiProvider = mock(AIProvider.class);

        ChatController chatController = new ChatController(
                providerFactory,
                conversationService
        );

        mockMvc = MockMvcBuilders.standaloneSetup(chatController).build();
    }

    @Test
    void shouldSaveUserMessageAndAiResponseToConversation() throws Exception {

        // Arrange - förbereder testdata
        when(providerFactory.getProvider("groq")).thenReturn(aiProvider);
        when(aiProvider.generateResponse("Hello")).thenReturn("Hello from AI");
        when(aiProvider.getProviderName()).thenReturn("groq");
        when(aiProvider.getModelName()).thenReturn("openai/gpt-oss-20b");

        // Act & Assert - skickar request och kontrollerar svaret
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "message": "Hello",
                                    "provider": "groq",
                                    "conversationId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value("Hello from AI"));

        // Kontrollerar att användarens meddelande och AI-svaret sparas
        verify(conversationService).saveMessage(
                1L, "user", "Hello", "groq", "openai/gpt-oss-20b"
        );

        verify(conversationService).saveMessage(
                1L, "assistant", "Hello from AI", "groq", "openai/gpt-oss-20b"
        );
    }

    @Test
    void shouldReturnNotFoundWhenConversationDoesNotExist() throws Exception {

        // Arrange - förbereder en provider
        when(providerFactory.getProvider("groq")).thenReturn(aiProvider);
        when(aiProvider.generateResponse("Hello")).thenReturn("Hello from AI");
        when(aiProvider.getProviderName()).thenReturn("groq");
        when(aiProvider.getModelName()).thenReturn("openai/gpt-oss-20b");

        // Simulerar att konversationen inte finns
        doThrow(new ResponseStatusException(
                org.springframework.http.HttpStatus.NOT_FOUND,
                "Conversation not found!"
        )).when(conversationService).saveMessage(
                eq(999L),
                anyString(),
                anyString(),
                anyString(),
                anyString()
        );

        // Act & Assert
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "message": "Hello",
                                "provider": "groq",
                                "conversationId": 999
                            }
                            """))
                .andExpect(status().isNotFound());

        // Kontrollerar att AI:n inte anropas när konversationen saknas
        verify(aiProvider, never()).generateResponse(anyString());
    }

}