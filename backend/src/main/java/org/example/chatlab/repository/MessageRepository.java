package org.example.chatlab.repository;

import org.example.chatlab.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message,Long> {

    //Låter Spring Data JPA automatiskt hitta alla meddelande som tillhör viss konversation
    List<Message> findByConversation_Id(Long conversationId);

    // Hämtar meddelanden för en konversation sorterade efter skapandetid, äldst först
    List<Message> findByConversation_IdOrderByCreatedAtAsc(Long conversationId);

}
