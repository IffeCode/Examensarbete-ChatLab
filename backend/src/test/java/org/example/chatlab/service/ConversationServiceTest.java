package org.example.chatlab.service;

import org.example.chatlab.entity.Conversation;
import org.example.chatlab.repository.ConversationRepository;
import org.example.chatlab.repository.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ConversationServiceTest {

    private ConversationRepository conversationRepository;
    private MessageRepository messageRepository;
    private ConversationService conversationService;

    @BeforeEach
    void setup() {

        // Skapar mockade repositories utan att ansluta till databasen
        conversationRepository = mock(ConversationRepository.class);
        messageRepository = mock(MessageRepository.class);

        // Skapar service med de mockade repositories
        conversationService = new ConversationService(
                conversationRepository,
                messageRepository
        );
    }

    @Test
    void shouldCreateConversation() {

        // Arrange - förbereder testdata
        String title = "Test conversation";

        Conversation savedConversation = new Conversation();
        savedConversation.setTitle(title);

        when(conversationRepository.save(any(Conversation.class)))
                .thenReturn(savedConversation);

        // Act - anropar metoden som testas
        Conversation result = conversationService.createConversation(title);

        // Assert - kontrollerar resultatet
        assertNotNull(result);
        assertEquals(title, result.getTitle());

        // Kontrollerar att repository.save() anropades
        verify(conversationRepository, times(1))
                .save(any(Conversation.class));
    }
}