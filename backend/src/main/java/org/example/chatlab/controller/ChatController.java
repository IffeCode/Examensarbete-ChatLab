package org.example.chatlab.controller;


import jakarta.validation.Valid;
import org.example.chatlab.dto.ChatRequest;
import org.example.chatlab.dto.ChatResponse;
import org.example.chatlab.provider.AIProvider;
import org.example.chatlab.provider.AIProviderFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    //Ansvarar för att välja rätt AI-levenratör
    private final AIProviderFactory providerFactory;

    //Injicerar fabriken automatiskt via konstruktorn
    public ChatController(AIProviderFactory providerFactory) {
        this.providerFactory = providerFactory;
    }

    @PostMapping
    public ChatResponse sendMessage(@Valid @RequestBody ChatRequest chatRequest) {

        AIProvider provider = providerFactory.getProvider(chatRequest.getProvider());

        String response = provider.generateResponse(chatRequest.getMessage());

        return new ChatResponse(
                response,
                provider.getProviderName(),
                provider.getModelName()
        );

    }


}
