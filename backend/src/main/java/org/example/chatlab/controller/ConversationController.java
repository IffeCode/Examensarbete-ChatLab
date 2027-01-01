package org.example.chatlab.controller;

import jakarta.validation.Valid;
import org.example.chatlab.dto.CreateConversationRequest;
import org.example.chatlab.dto.MessageResponse;
import org.example.chatlab.entity.Conversation;
import org.example.chatlab.entity.Message;
import org.example.chatlab.service.ConversationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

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

    // Hämtar meddelanden och omvandlar dem till DTO-objekt
    @GetMapping("/{conversationId}/messages")
    public List<MessageResponse> getMessages(@PathVariable Long conversationId) {

        return conversationService.getMessages(conversationId)
                .stream()
                .map(message -> new MessageResponse(
                        message.getId(),
                        message.getRole(),
                        message.getContent(),
                        message.getProvider(),
                        message.getModel(),
                        message.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    // Hämtar en specifik konversation via dess ID
    @GetMapping("/{conversationId}")
    public Conversation getConversation(@PathVariable Long conversationId) {
        return conversationService.getConversation(conversationId);
    }

    @GetMapping
    public List<Conversation> getAllConversations() {

        // Hämtar samtliga konversationer
        return conversationService.getAllConversations();
    }

    // Uppdaterar titeln på en befintlig konversation
    @PutMapping("/{conversationId}")
    public Conversation updateConversation(
            @PathVariable Long conversationId,
            @Valid @RequestBody CreateConversationRequest request) {

        return conversationService.updateConversation(
                conversationId,
                request.getTitle()
        );
    }


    // Raderar en konversation via dess ID
    @DeleteMapping("/{conversationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConversation(@PathVariable Long conversationId) {
        conversationService.deleteConversation(conversationId);
    }

}