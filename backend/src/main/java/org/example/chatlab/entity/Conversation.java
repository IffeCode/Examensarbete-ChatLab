package org.example.chatlab.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    // Sparar tidpunkten då konversationen skapades
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Sparar tidpunkten då konversationen senast uppdaterades
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Conversation() {
    }

    // Körs automatiskt innan en ny konversation sparas
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    // Körs automatiskt innan en befintlig konversation uppdateras
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}