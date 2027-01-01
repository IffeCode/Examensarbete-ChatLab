package org.example.chatlab.service;

import org.example.chatlab.entity.Conversation;
import org.example.chatlab.entity.Message;
import org.example.chatlab.repository.ConversationRepository;
import org.example.chatlab.repository.MessageRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;

    private final MessageRepository messageRepository;

    public ConversationService(ConversationRepository conversationRepository,
                               MessageRepository messageRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    //Skapar en ny konversation och sparar den i databasen
    @Transactional
    public Conversation createConversation(String title) {

        Conversation conversation = new Conversation();
        conversation.setTitle(title);

        return conversationRepository.save(conversation);
    }

    // Sparar ett nytt meddelande i en befintlig konversation
    @Transactional
    public Message saveMessage(
            Long conversationId,
            String role,
            String content,
            String provider,
            String model){

        // Kontrollerar att konversationen finns innan meddelandet sparas
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conversation not found!"
                ));

        Message message = new Message();


        message.setConversation(conversation);
        message.setRole(role);
        message.setContent(content);
        message.setProvider(provider);
        message.setModel(model);

        // Sparar meddelandet
        Message savedMessage = messageRepository.save(message);

// Uppdaterar konversationens tidsstämpel när ett nytt meddelande sparas
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        return savedMessage;
    }

    // Hämtar samtliga meddelanden från en konversation
    @Transactional(readOnly = true)
    public List<Message> getMessages(Long conversationId) {

        // Kontrollerar att konversationen existerar
        if (!conversationRepository.existsById(conversationId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Conversation not found!"
            );
        }

        return messageRepository.findByConversation_IdOrderByCreatedAtAsc(conversationId);
    }

    // Hämtar en konversation via dess ID
    @Transactional(readOnly = true)
    public Conversation getConversation(Long conversationId) {

        return conversationRepository.findById(conversationId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Conversation not found!"
                        )
                );
    }

    // Raderar en konversation och dess tillhörande meddelanden
    @Transactional
    public void deleteConversation(Long conversationId) {

        // Kontrollerar att konversationen existerar
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Conversation not found!"
                        )
                );

        // Raderar först alla meddelanden som tillhör konversationen
        messageRepository.deleteAll(messageRepository.findByConversation_Id(conversationId));

        // Raderar därefter konversationen
        conversationRepository.delete(conversation);
    }

    // Uppdaterar titeln på en befintlig konversation
    @Transactional
    public Conversation updateConversation(Long conversationId, String title) {

        // Hämtar konversationen eller returnerar 404
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Conversation not found!"
                        )
                );

        // Uppdaterar titeln
        conversation.setTitle(title);

        // Sparar ändringen
        return conversationRepository.save(conversation);
    }

    @Transactional(readOnly = true)
    public List<Conversation> getAllConversations() {

        // Hämtar alla konversationer med senast uppdaterade först
        return conversationRepository.findAllByOrderByUpdatedAtDesc();
    }

}
