package org.example.chatlab.controller;

import jakarta.validation.Valid;
import org.example.chatlab.dto.CreateConversationRequest;
import org.example.chatlab.entity.Conversation;
import org.example.chatlab.entity.Message;
import org.example.chatlab.service.ConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    // Injicerar ConversationService via konstruktorn
    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    // Skapar en ny konversation efter att requesten har validerats
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Conversation createConversation(
            @Valid @RequestBody CreateConversationRequest request) {

        return conversationService.createConversation(request.getTitle());
    }

    // Hämtar samtliga meddelanden från en konversation
    @GetMapping("/{conversationId}/messages")
    public List<Message> getMessages(@PathVariable Long conversationId) {

        return conversationService.getMessages(conversationId);
    }
}