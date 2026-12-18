package org.example.chatlab.entity;

import jakarta.persistence.*;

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

    private String role;

    //TEXT - get innehållet utrymme för längre AI-svar
    @Column(columnDefinition = "TEXT")
    private String content;

    public Message() {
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
}
