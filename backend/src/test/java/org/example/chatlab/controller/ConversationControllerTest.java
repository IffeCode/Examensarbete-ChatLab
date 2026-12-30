package org.example.chatlab.controller;


import org.example.chatlab.entity.Conversation;
import org.example.chatlab.service.ConversationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
public class ConversationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConversationService conversationService;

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

}
