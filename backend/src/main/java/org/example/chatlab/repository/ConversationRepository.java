package org.example.chatlab.repository;

import org.example.chatlab.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation,Long> {

    List<Conversation> findAllByOrderByUpdatedAtDesc();

}
