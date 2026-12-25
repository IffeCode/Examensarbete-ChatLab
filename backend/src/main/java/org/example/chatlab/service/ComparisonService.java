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
        CompletableFuture<ComparisonResult> groqFuture =
                CompletableFuture.supplyAsync(() -> generateResult(groq, prompt));

        // Startar Ollamas svarsgenerering parallellt i en separat tråd.
        CompletableFuture<ComparisonResult> ollamaFuture =
                CompletableFuture.supplyAsync(() -> generateResult(ollama, prompt));

        //Väntar på att båda agenterna blir klara
        ComparisonResult groqResult = groqFuture.join();
        ComparisonResult ollamaResult = ollamaFuture.join();

        //Kontrollerar om båda leverantörer misslyckas
        if (groqResult.getError() !=null && ollamaResult.getError() !=null) {

            //Om - avbrytjämförelse om ingen AI-levenrantör kunde svara
            throw new IllegalStateException(
                    "Both AI providers are currently unavailable!"
            );

        }

        //Samlar resultaten i en gemensam respons
        return new ComparisonResponse(List.of(groqResult, ollamaResult));

    }

    private ComparisonResult generateResult(AIProvider provider, String prompt){

        try{
            String response = provider.generateResponse(prompt);

            return new ComparisonResult(
                    provider.getProviderName(),
                    provider.getModelName(),
                    response
            );
        } catch (Exception ex){

            return new ComparisonResult(
                    provider.getProviderName(),
                    provider.getModelName(),
                    null,
                    "AI provider is currently unavailable!"
            );
        }
    }


}
