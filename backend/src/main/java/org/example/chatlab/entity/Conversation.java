package org.example.chatlab.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    //Sparar den tidspunkt konversationen skapades
    private LocalDateTime created_at;

    //Sparar den tidspunkt konversationen senast uppdaterades
    private LocalDateTime updated_at;

    public Conversation() {
    }

    //Körs automatiskt innan en ny konversation sparas
   @PrePersist
   protected void onCreate() {
        created_at = LocalDateTime.now();
        updated_at = LocalDateTime.now();
   }

    //Körs automatiskt innan en befintlig konversation uppdateras
    @PreUpdate
    protected void onUpdate(){
        updated_at = LocalDateTime.now();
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

    public LocalDateTime getCreated_at() {
        return created_at;
    }

    public LocalDateTime getUpdated_at() {
        return updated_at;
    }
}
