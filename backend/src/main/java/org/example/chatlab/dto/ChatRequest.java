package org.example.chatlab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ChatRequest {

    /*
    NotBlank - hindrar tomma meddelanden och meddelande med enbart blanksteg
    Size - begränsar meddelandets längd
     */
    @NotBlank(message = "Message cannot be empty!")
    @Size(max = 10000, message = "Message cannot exceed 10000 characters!")
    private String message;

    @NotBlank(message = "Provider cannot be empty!")
    //Pattern - tillåter endast Ollama och Gemini
    @Pattern(regexp = "(?i)^(ollama|groq)$",
            message = "Provider must be either ollama or groq!")
    private String provider;

    @NotNull(message = "Conversation ID cannot be empty!")
    private Long conversationId;


    // Tom konstruktor som behövs för att Spring ska kunna skapa objektet från JSON.
    public ChatRequest() {
    }

    // Konstruktor för att skapa en request med meddelande och leverantör.
    public ChatRequest(String message, String provider) {
        this.message = message;
        this.provider = provider;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }
}
