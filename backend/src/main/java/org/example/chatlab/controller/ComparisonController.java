package org.example.chatlab.controller;

import jakarta.validation.Valid;
import org.example.chatlab.dto.ComparisonRequest;
import org.example.chatlab.dto.ComparisonResponse;
import org.example.chatlab.service.ComparisonService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat/compare")
public class ComparisonController {

    // Ansvarar för att utföra jämförelsen mellan AI-agenterna.
    private final ComparisonService  comparisonService;

    public ComparisonController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }

    @PostMapping
    public ComparisonResponse compareResponse(
            @Valid @RequestBody ComparisonRequest comparisonRequest) {

        // Skickar frågan vidare till jämförelsetjänsten.
        return comparisonService.comparisonResponse(comparisonRequest.getMessage());

    }

}
