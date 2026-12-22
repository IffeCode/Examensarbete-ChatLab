package org.example.chatlab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ComparisonRequest {

    @NotBlank(message = "Message cannot be empty!")
    @Size(max = 10000, message = "Message cannot exceed 10000 characters!")
    private String message;

    //Tom konstruktor som behövs för att Spring ska kunna skapa objektet från JSON
    public ComparisonRequest() {
    }

    // Konstruktor för att skapa en jämförelseförfrågan.
    public ComparisonRequest(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
