package org.example.chatlab.dto;

import java.time.LocalDateTime;

public class MessageResponse {

    private Long id;
    private String role;
    private String content;
    private String provider;
    private String model;
    private LocalDateTime createdAt;

    public MessageResponse(
            Long id,
            String role,
            String content,
            String provider,
            String model,
            LocalDateTime createdAt) {

        this.id = id;
        this.role = role;
        this.content = content;
        this.provider = provider;
        this.model = model;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }

    public String getProvider() {
        return provider;
    }

    public String getModel() {
        return model;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}