package org.example.chatlab.controller;

import org.example.chatlab.entity.Conversation;
import org.example.chatlab.service.ConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    // Injicerar ConversationService via konstruktorn
    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Conversation createConversation(@RequestBody Conversation conversation) {

        // Skapar en ny konversation med den angivna titeln
        return conversationService.createConversation(conversation.getTitle());
    }
}