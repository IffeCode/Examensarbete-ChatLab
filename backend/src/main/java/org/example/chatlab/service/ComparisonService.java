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

    //Ansvarar för att hämta rätt AI-leverantör
    private final AIProviderFactory providerFactory;

    //Injicerar fabriken via konstruktorn
    public ComparisonService(AIProviderFactory providerFactory) {
        this.providerFactory = providerFactory;
    }

    public ComparisonResponse comparisonResponse(String prompt) {

        // Hämtar Groq och Ollama från AIProviderFactory.
        AIProvider groq = providerFactory.getProvider("groq");
        AIProvider ollama =  providerFactory.getProvider("ollama");

        // Startar Ollamas svarsgenerering parallellt i en separat tråd.
        CompletableFuture<String> groqFuture =
                CompletableFuture.supplyAsync(() -> groq.generateResponse(prompt));

        // Startar Ollamas svarsgenerering parallellt i en separat tråd.
        CompletableFuture<String> ollamaFuture =
                CompletableFuture.supplyAsync(() -> ollama.generateResponse(prompt));

        //Väntar på att båda agenterna blir klara
        String groqResponse = groqFuture.join();
        String ollamaResponse = ollamaFuture.join();

        //Skapar ett separat resultat för respektive AI-agent
        ComparisonResult groqResult = new ComparisonResult(
                groq.getProviderName(),
                groq.getModelName(),
                groqResponse
        );

        ComparisonResult ollamaResult = new ComparisonResult(
                ollama.getProviderName(),
                ollama.getModelName(),
                ollamaResponse
        );

        //Samlar resultaten i en gemensam respons
        return new ComparisonResponse(List.of(groqResult, ollamaResult));

    }


}
