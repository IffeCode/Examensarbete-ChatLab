package org.example.chatlab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateConversationRequest {

    @NotBlank(message = "Conversation title cannot be empty")
    @Size(max = 100, message = "Conversation title cannot exceed 100 characters")
    private String title;


    public CreateConversationRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}