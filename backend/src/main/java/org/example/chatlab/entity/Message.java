package org.example.chatlab.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Flera till en - flera meddelande kan till höra samma konversation
    //LAZY - Konversationen hämtas inte varje gång ett meddelande hämtas
    @ManyToOne(fetch = FetchType.LAZY)
    //Skapar koppling via conversation_id
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    // Anger om meddelandet kommer från användaren eller AI-agenten
    private String role;

    //TEXT - get innehållet utrymme för längre AI-svar
    @Column(columnDefinition = "TEXT")
    private String content;

    //Anger vilken AI-leverantör som genererade svaret
    private String provider;

    //Anger vilken AI-modell som genererade svaret
    private String model;

    // Sparar tidpunkten då meddelandet skapades
    private LocalDateTime created_at;


    public Message() {
    }

    @PrePersist
    protected void onCreate() {
        created_at = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Conversation getConversation() {
        return conversation;
    }

    public void setConversation(Conversation conversation) {
        this.conversation = conversation;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public LocalDateTime getCreated_at() {
        return created_at;
    }
}
