
package org.example.chatlab.service;

import org.example.chatlab.dto.ComparisonResponse;
import org.example.chatlab.dto.ComparisonResult;
import org.example.chatlab.provider.AIProvider;
import org.example.chatlab.provider.AIProviderFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class ComparisonService {

    // Ansvarar för att hämta rätt AI-leverantör
    private final AIProviderFactory providerFactory;

    // Injicerar fabriken via konstruktorn
    public ComparisonService(AIProviderFactory providerFactory) {
        this.providerFactory = providerFactory;
    }

    public ComparisonResponse comparisonResponse(String prompt) {

        // Hämtar Groq och Ollama från AIProviderFactory
        AIProvider groq = providerFactory.getProvider("groq");
        AIProvider ollama = providerFactory.getProvider("ollama");

        // Startar Groqs svarsgenerering parallellt
        CompletableFuture<ComparisonResult> groqFuture =
                CompletableFuture.supplyAsync(() -> generateResult(groq, prompt));

        // Startar Ollamas svarsgenerering parallellt
        CompletableFuture<ComparisonResult> ollamaFuture =
                CompletableFuture.supplyAsync(() -> generateResult(ollama, prompt));

        // Väntar på att båda agenterna blir klara
        ComparisonResult groqResult = groqFuture.join();
        ComparisonResult ollamaResult = ollamaFuture.join();

        // Kontrollerar om båda leverantörerna misslyckades
        if (groqResult.getError() != null && ollamaResult.getError() != null) {

            // Avbryter jämförelsen om ingen AI-leverantör kunde svara
            throw new IllegalStateException(
                    "Both AI providers are currently unavailable!"
            );
        }

        // Samlar båda agenternas resultat i en gemensam respons
        return new ComparisonResponse(List.of(groqResult, ollamaResult));
    }

    private ComparisonResult generateResult(AIProvider provider, String prompt) {

        try {
            // Skickar användarens prompt till den aktuella AI-agenten
            String response = provider.generateResponse(prompt);

            return new ComparisonResult(
                    provider.getProviderName(),
                    provider.getModelName(),
                    response
            );

        } catch (Exception ex) {

            // Returnerar ett fel för agenten utan att påverka den andra
            return new ComparisonResult(
                    provider.getProviderName(),
                    provider.getModelName(),
                    null,
                    "AI provider is currently unavailable!"
            );
        }
    }
}
