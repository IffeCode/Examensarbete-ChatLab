package org.example.chatlab.controller;


import org.example.chatlab.entity.Conversation;
import org.example.chatlab.entity.Message;
import org.example.chatlab.service.ConversationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
public class ConversationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConversationService conversationService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateConversation() throws Exception {

        // Arrange - förbereder JSON-requesten
        String requestBody = """
                {
                    "title": "Test conversation"
                }
                """;

        // Act - skickar POST-anropet till API:t
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))

                // Assert - kontrollerar det förväntade resultatet
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Test conversation"));
    }

    @Test
    void shouldRejectConversationWithEmptyTitle() throws Exception {
        // Arrange - förbereder en request med tom titel
        String requestBody = """
            {
                "title": ""
            }
            """;

        // Act & Assert - förväntar oss HTTP 400 Bad Request
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectConversationWithWhitespaceOnlyTitle() throws Exception {
        // Arrange - förbereder en request med enbart blanksteg
        String requestBody = """
            {
                "title": "   "
            }
            """;

        // Act & Assert - förväntar oss HTTP 400 Bad Request
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectConversationWithoutTitle() throws Exception {
        // Arrange - förbereder en request utan title-fält
        String requestBody = """
            {}
            """;

        // Act & Assert - förväntar oss HTTP 400 Bad Request
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectConversationWithTitleLongerThan100Characters() throws Exception {
        // Arrange - skapar en titel som överskrider maxgränsen
        String longTitle = "A".repeat(101);

        String requestBody = """
            {
                "title": "%s"
            }
            """.formatted(longTitle);

        // Act & Assert - förväntar oss HTTP 400 Bad Request
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldAcceptConversationWithTitleOfExactly100Characters() throws Exception {
        // Arrange - skapar en titel med exakt 100 tecken
        String title = "A".repeat(100);

        String requestBody = """
            {
                "title": "%s"
            }
            """.formatted(title);

        // Act & Assert - förväntar oss HTTP 201 Created
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value(title));
    }

    @Test
    void shouldAcceptConversationWithLeadingAndTrailingWhitespace() throws Exception {
        // Arrange - skapar en titel med mellanslag före och efter texten
        String title = "  My conversation  ";

        String requestBody = """
            {
                "title": "%s"
            }
            """.formatted(title);

        // Act & Assert - förväntar oss HTTP 201 Created
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value(title));
    }

    @Test
    void shouldRejectRequestWithoutBody() throws Exception {
        // Act & Assert - förväntar oss HTTP 400 Bad Request
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {
        // Arrange - förbereder felaktigt formaterad JSON
        String requestBody = """
            {
                "title": "Test conversation"
            """;

        // Act & Assert - förväntar oss HTTP 400 Bad Request
        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnEmptyListWhenConversationHasNoMessages() throws Exception {

        // Arrange - skapar en konversation utan meddelanden
        Conversation conversation = conversationService.createConversation(
                "Empty conversation"
        );

        // Act & Assert - förväntar HTTP 200 och en tom JSON-lista
        mockMvc.perform(get("/api/conversations/" + conversation.getId() + "/messages"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void shouldReturnNotFoundWhenConversationDoesNotExist() throws Exception {

        // Arrange - använder ett ID som inte finns i databasen
        Long nonExistingId = Long.MAX_VALUE;

        // Act & Assert - förväntar HTTP 404 Not Found
        mockMvc.perform(get("/api/conversations/" + nonExistingId + "/messages"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnMessagesWhenConversationContainsMessages() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation(
                "Test conversation"
        );

        // Sparar ett användarmeddelande
        conversationService.saveMessage(
                conversation.getId(),
                "user",
                "Hello!",
                null,
                null
        );

        // Sparar ett AI-svar
        conversationService.saveMessage(
                conversation.getId(),
                "assistant",
                "Hello! How can I help you?",
                "groq",
                "openai/gpt-oss-20b"
        );

        // Act & Assert - kontrollerar att båda meddelandena returneras
        mockMvc.perform(get("/api/conversations/" + conversation.getId() + "/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].role").value("user"))
                .andExpect(jsonPath("$[0].content").value("Hello!"))
                .andExpect(jsonPath("$[1].role").value("assistant"))
                .andExpect(jsonPath("$[1].content").value("Hello! How can I help you?"))
                .andExpect(jsonPath("$[1].provider").value("groq"))
                .andExpect(jsonPath("$[1].model").value("openai/gpt-oss-20b"));
    }

    @Test
    void shouldReturnConversationWhenItExists() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Test conversation");

        // Act & Assert - kontrollerar att konversationen returneras med metadata
        mockMvc.perform(get("/api/conversations/" + conversation.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(conversation.getId()))
                .andExpect(jsonPath("$.title").value("Test conversation"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void shouldReturnNotFoundWhenRequestedConversationDoesNotExist() throws Exception {

        // Arrange - använder ett ID som inte finns i databasen
        Long nonExistingId = Long.MAX_VALUE;

        // Act & Assert - förväntar HTTP 404 Not Found
        mockMvc.perform(get("/api/conversations/" + nonExistingId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteConversationWhenItExists() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Conversation to delete");

        // Act & Assert - förväntar HTTP 204 No Content
        mockMvc.perform(delete("/api/conversations/" + conversation.getId()))
                .andExpect(status().isNoContent());

        // Kontrollerar att konversationen verkligen har raderats
        mockMvc.perform(get("/api/conversations/" + conversation.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonExistingConversation() throws Exception {

        // Arrange - använder ett ID som inte finns i databasen
        Long nonExistingId = Long.MAX_VALUE;

        // Act & Assert - förväntar HTTP 404 Not Found
        mockMvc.perform(delete("/api/conversations/" + nonExistingId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteConversationAndItsMessages() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Conversation to delete");

        // Sparar ett meddelande i konversationen
        conversationService.saveMessage(
                conversation.getId(),
                "user",
                "This message should be deleted",
                null,
                null
        );

        // Act - raderar konversationen
        mockMvc.perform(delete("/api/conversations/" + conversation.getId()))
                .andExpect(status().isNoContent());

        // Assert - kontrollerar att konversationen är borta
        mockMvc.perform(get("/api/conversations/" + conversation.getId()))
                .andExpect(status().isNotFound());

        // Kontrollerar att meddelandena inte längre kan hämtas
        mockMvc.perform(get("/api/conversations/" + conversation.getId() + "/messages"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateConversationTitle() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Old title");

        // Act & Assert - uppdaterar titeln
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "New title"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(conversation.getId()))
                .andExpect(jsonPath("$.title").value("New title"));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistingConversation() throws Exception {

        // Arrange - använder ett ID som inte finns i databasen
        Long nonExistingId = Long.MAX_VALUE;

        // Act & Assert - förväntar HTTP 404 Not Found
        mockMvc.perform(put("/api/conversations/" + nonExistingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "New title"
                            }
                            """))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectEmptyTitleWhenUpdatingConversation() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Original title");

        // Act & Assert - försöker uppdatera med en tom titel
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": ""
                            }
                            """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectWhitespaceOnlyTitleWhenUpdatingConversation() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Original title");

        // Act & Assert - försöker uppdatera med en titel som bara innehåller blanksteg
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "   "
                            }
                            """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectTitleLongerThan100CharactersWhenUpdatingConversation() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Original title");

        // Skapar en titel som är längre än tillåtna 100 tecken
        String longTitle = "a".repeat(101);

        // Act & Assert - försöker uppdatera med den för långa titeln
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "%s"
                            }
                            """.formatted(longTitle)))
                .andExpect(status().isBadRequest());
    }
    @Test
    void shouldAcceptTitleWithExactly100CharactersWhenUpdatingConversation() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Original title");

        // Skapar en titel med exakt 100 tecken
        String validTitle = "a".repeat(100);

        // Act & Assert - uppdateringen ska lyckas
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "%s"
                            }
                            """.formatted(validTitle)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(validTitle));
    }

    @Test
    void shouldUpdateUpdatedAtWhenConversationIsUpdated() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Original title");

        // Sparar den ursprungliga tidsstämpeln
        LocalDateTime originalUpdatedAt = conversation.getUpdatedAt();

        // Väntar så att tidsstämpeln säkert hinner ändras
        Thread.sleep(1100);

        // Act - uppdaterar konversationens titel
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Updated title"
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"));

        // Assert - hämtar den uppdaterade konversationen
        Conversation updatedConversation =
                conversationService.getConversation(conversation.getId());

        // Kontrollerar att updatedAt har ändrats
        assertTrue(updatedConversation.getUpdatedAt().isAfter(originalUpdatedAt));
    }

    @Test
    void shouldKeepCreatedAtUnchangedWhenConversationIsUpdated() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation = conversationService.createConversation("Original title");

        // Hämtar skapandetiden med samma precision som databasen använder
        LocalDateTime originalCreatedAt =
                conversationService.getConversation(conversation.getId()).getCreatedAt();

        // Act - uppdaterar konversationens titel
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Updated title"
                            }
                            """))
                .andExpect(status().isOk());

        // Assert - hämtar den uppdaterade konversationen
        Conversation updatedConversation =
                conversationService.getConversation(conversation.getId());

        // Kontrollerar att createdAt inte har ändrats
        assertEquals(originalCreatedAt, updatedConversation.getCreatedAt());
    }

    @Test
    void shouldRejectUpdateWithoutRequestBody() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Original title");

        // Act & Assert - försöker uppdatera utan request body
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectMalformedJsonWhenUpdatingConversation() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Original title");

        // Act & Assert - skickar felaktig JSON
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Updated title"
                            """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectUpdateWithoutTitle() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Original title");

        // Act & Assert - skickar JSON utan title
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                            }
                            """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldAcceptTitleWithSurroundingWhitespaceWhenUpdatingConversation() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Original title");

        // Act & Assert - uppdaterar med blanksteg runt titeln
        mockMvc.perform(put("/api/conversations/" + conversation.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "  Updated title  "
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("  Updated title  "));
    }

    // Frontend test

    @Test
    void shouldReturnAllConversations() throws Exception {

        // Arrange - skapar två konversationer
        conversationService.createConversation("First conversation");
        conversationService.createConversation("Second conversation");

        // Act & Assert - hämtar alla konversationer
        mockMvc.perform(get("/api/conversations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title",
                        org.hamcrest.Matchers.hasItems(
                                "First conversation",
                                "Second conversation"
                        )));
    }

    @Test
    void shouldReturnConversationsOrderedByLatestUpdate() throws Exception {

        // Arrange - skapar två konversationer
        Conversation firstConversation =
                conversationService.createConversation("First conversation");

        conversationService.createConversation("Second conversation");

        // Uppdaterar den första konversationen så att den blir senast ändrad
        conversationService.updateConversation(
                firstConversation.getId(),
                "Updated first conversation"
        );

        // Act & Assert - kontrollerar att senast uppdaterade visas först
        mockMvc.perform(get("/api/conversations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id")
                        .value(firstConversation.getId().intValue()));
    }

    @Test
    void shouldReturnConversationMetadataForAllConversations() throws Exception {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Metadata test");

        // Act & Assert - kontrollerar att metadata returneras
        mockMvc.perform(get("/api/conversations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == "
                        + conversation.getId() + ")].title")
                        .value(org.hamcrest.Matchers.hasItem("Metadata test")))
                .andExpect(jsonPath("$[?(@.id == "
                        + conversation.getId() + ")].createdAt").exists())
                .andExpect(jsonPath("$[?(@.id == "
                        + conversation.getId() + ")].updatedAt").exists());
    }

    @Test
    void shouldDeleteConversationWithoutMessages() throws Exception {

        // Arrange - skapar en konversation utan meddelanden
        Conversation conversation =
                conversationService.createConversation("Empty conversation");

        // Act & Assert - raderar konversationen
        mockMvc.perform(delete("/api/conversations/" + conversation.getId()))
                .andExpect(status().isNoContent());

        // Kontrollerar att konversationen inte längre finns
        mockMvc.perform(get("/api/conversations/" + conversation.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteAllMessagesWhenConversationIsDeleted() throws Exception {

        // Arrange - skapar en konversation med flera meddelanden
        Conversation conversation =
                conversationService.createConversation("Conversation with messages");

        conversationService.saveMessage(
                conversation.getId(), "user", "First message", "groq", "test-model"
        );

        conversationService.saveMessage(
                conversation.getId(), "assistant", "First response", "groq", "test-model"
        );

        conversationService.saveMessage(
                conversation.getId(), "user", "Second message", "ollama", "test-model"
        );

        // Act - raderar konversationen
        mockMvc.perform(delete("/api/conversations/" + conversation.getId()))
                .andExpect(status().isNoContent());

        // Assert - konversationen och dess meddelanden ska inte längre finnas
        mockMvc.perform(get("/api/conversations/" + conversation.getId() + "/messages"))
                .andExpect(status().isNotFound());
    }
    @Test
    void shouldThrowNotFoundWhenSavingMessageToNonExistingConversation() {

        // Arrange - använder ett konversations-ID som inte finns
        Long nonExistingConversationId = -1L;

        // Act & Assert - förväntar sig HTTP 404
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> conversationService.saveMessage(
                        nonExistingConversationId,
                        "user",
                        "Hello",
                        "groq",
                        "test-model"
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void shouldSaveMessageWithCorrectDetails() {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Test conversation");

        // Act - sparar ett meddelande
        Message savedMessage = conversationService.saveMessage(
                conversation.getId(),
                "user",
                "Hello ChatLab",
                "groq",
                "openai/gpt-oss-20b"
        );

        // Assert - kontrollerar att meddelandets information sparades korrekt
        assertNotNull(savedMessage.getId());
        assertEquals("user", savedMessage.getRole());
        assertEquals("Hello ChatLab", savedMessage.getContent());
        assertEquals("groq", savedMessage.getProvider());
        assertEquals("openai/gpt-oss-20b", savedMessage.getModel());
        assertEquals(conversation.getId(), savedMessage.getConversation().getId());
        assertNotNull(savedMessage.getCreatedAt());
    }

    @Test
    void shouldReturnMessagesInCreationOrder() {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Message order test");

        // Sparar tre meddelanden i följd
        conversationService.saveMessage(
                conversation.getId(), "user", "First", "groq", "test-model"
        );

        conversationService.saveMessage(
                conversation.getId(), "assistant", "Second", "groq", "test-model"
        );

        conversationService.saveMessage(
                conversation.getId(), "user", "Third", "ollama", "test-model"
        );

        // Act - hämtar meddelandena
        List<Message> messages =
                conversationService.getMessages(conversation.getId());

        // Assert - kontrollerar antal och ordning
        assertEquals(3, messages.size());
        assertEquals("First", messages.get(0).getContent());
        assertEquals("Second", messages.get(1).getContent());
        assertEquals("Third", messages.get(2).getContent());
    }

    @Test
    void shouldUpdateConversationTimestampWhenMessageIsSaved() throws InterruptedException {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Timestamp test");

        // Hämtar den ursprungliga tidsstämpeln från databasen
        LocalDateTime originalUpdatedAt =
                conversationService.getConversation(conversation.getId()).getUpdatedAt();

        // Väntar så att tidsstämpeln säkert kan skilja sig
        Thread.sleep(1100);

        // Act - sparar ett nytt meddelande
        conversationService.saveMessage(
                conversation.getId(),
                "user",
                "Hello",
                "groq",
                "test-model"
        );

        // Hämtar konversationen på nytt från databasen
        Conversation updatedConversation =
                conversationService.getConversation(conversation.getId());

        // Assert - kontrollerar att updatedAt har ändrats
        assertTrue(updatedConversation.getUpdatedAt().isAfter(originalUpdatedAt));
    }

    @Test
    void shouldKeepCreatedAtUnchangedWhenMessageIsSaved() {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("CreatedAt test");

        // Hämtar tidsstämpeln från databasen för korrekt precision
        LocalDateTime originalCreatedAt =
                conversationService.getConversation(conversation.getId()).getCreatedAt();

        // Act - sparar ett meddelande
        conversationService.saveMessage(
                conversation.getId(),
                "user",
                "Hello",
                "groq",
                "test-model"
        );

        // Hämtar konversationen på nytt
        Conversation updatedConversation =
                conversationService.getConversation(conversation.getId());

        // Assert - createdAt ska vara oförändrad
        assertEquals(
                originalCreatedAt,
                updatedConversation.getCreatedAt()
        );
    }

    @Test
    void shouldReturnMessagesSortedByCreatedAtAscending() {

        // Arrange - skapar en konversation
        Conversation conversation =
                conversationService.createConversation("Sorting test");

        // Sparar tre meddelanden i databasen
        Message first = conversationService.saveMessage(
                conversation.getId(), "user", "First", "groq", "test-model"
        );

        Message second = conversationService.saveMessage(
                conversation.getId(), "assistant", "Second", "groq", "test-model"
        );

        Message third = conversationService.saveMessage(
                conversation.getId(), "user", "Third", "ollama", "test-model"
        );

        // Tilldelar tidsstämplar i omvänd ordning mot insättningsordningen
        LocalDateTime baseTime = LocalDateTime.of(2027, 1, 1, 10, 0);

        jdbcTemplate.update(
                "UPDATE message SET created_at = ? WHERE id = ?",
                Timestamp.valueOf(baseTime.plusMinutes(2)), first.getId()
        );

        jdbcTemplate.update(
                "UPDATE message SET created_at = ? WHERE id = ?",
                Timestamp.valueOf(baseTime.plusMinutes(1)), second.getId()
        );

        jdbcTemplate.update(
                "UPDATE message SET created_at = ? WHERE id = ?",
                Timestamp.valueOf(baseTime), third.getId()
        );

        // Act - hämtar meddelandena
        List<Message> messages =
                conversationService.getMessages(conversation.getId());

        // Assert - tidigaste meddelandet ska komma först
        assertEquals(3, messages.size());
        assertEquals("Third", messages.get(0).getContent());
        assertEquals("Second", messages.get(1).getContent());
        assertEquals("First", messages.get(2).getContent());
    }

}
