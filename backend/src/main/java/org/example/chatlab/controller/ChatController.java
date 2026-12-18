package org.example.chatlab.controller;


import jakarta.validation.Valid;
import org.example.chatlab.dto.ChatRequest;
import org.example.chatlab.dto.ChatResponse;
import org.example.chatlab.provider.AIProvider;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AIProvider provider;

    public ChatController(AIProvider provider) {
        this.provider = provider;
    }

    @PostMapping
    public ChatResponse sendMessage(@Valid @RequestBody ChatRequest chatRequest) {

        String response = provider.generateResponse(chatRequest.getMessage());

        return new ChatResponse(
                response,
                provider.getProviderName(),
                provider.getModelName()
        );

    }


}
