package org.example.chatlab.controller;


import jakarta.validation.Valid;
import org.example.chatlab.dto.ChatRequest;
import org.example.chatlab.dto.ChatResponse;
import org.example.chatlab.provider.AIProvider;
import org.example.chatlab.provider.AIProviderFactory;
import org.example.chatlab.service.ConversationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    //Ansvarar för att välja rätt AI-levenratör
    private final AIProviderFactory providerFactory;

    private final ConversationService conversationService;

    // Injicerar fabriken och konversationstjänsten via konstruktorn
    public ChatController(
            AIProviderFactory providerFactory,
            ConversationService conversationService
    ) {
        this.providerFactory = providerFactory;
        this.conversationService = conversationService;
    }

    @PostMapping
    public ChatResponse sendMessage(@Valid @RequestBody ChatRequest chatRequest) {

        AIProvider provider = providerFactory.getProvider(chatRequest.getProvider());

        // Sparar användarens meddelande i konversationen
        conversationService.saveMessage(
                chatRequest.getConversationId(),
                "user",
                chatRequest.getMessage(),
                provider.getProviderName(),
                provider.getModelName()
        );


        String response = provider.generateResponse(chatRequest.getMessage());


        // Sparar AI:ns svar i konversationen
        conversationService.saveMessage(
                chatRequest.getConversationId(),
                "assistant",
                response,
                provider.getProviderName(),
                provider.getModelName()
        );

        return new ChatResponse(
                response,
                provider.getProviderName(),
                provider.getModelName()
        );

    }


}
