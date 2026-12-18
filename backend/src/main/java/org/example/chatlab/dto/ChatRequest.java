package org.example.chatlab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChatRequest {

    /*
    NotBlank - hindrar tomma meddelanden och meddelande med enbart blanksteg
    Size - begränsar meddelandets längd
     */
    @NotBlank(message = "Message cannot be empty!")
    @Size(max = 10000, message = "Message cannot exceed 10000 characters!")
    private String message;

    public ChatRequest() {
    }

    public ChatRequest(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
