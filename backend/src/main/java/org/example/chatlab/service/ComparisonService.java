package org.example.chatlab.service;

import org.example.chatlab.dto.ComparisonResponse;
import org.example.chatlab.dto.ComparisonResult;
import org.example.chatlab.provider.AIProvider;
import org.example.chatlab.provider.AIProviderFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class ComparisonService {

    //Ansvarar för att hämta rätt AI-leverantör
    private final AIProviderFactory providerFactory;

    private static final Logger logger = LoggerFactory.getLogger(ComparisonService.class);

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

        if (groqResult.getError() == null && ollamaResult.getError() ==null) {

            ComparisonResult originalGroqResult = groqResult;
            ComparisonResult originalOllamaResult = ollamaResult;

            //Groq kollar över Ollamas svar
            CompletableFuture<ComparisonResult> groqReviewFuture =
                    CompletableFuture.supplyAsync(() ->
                            generateReview(groq, prompt, originalOllamaResult));

            //Ollama kollar över Groqs svar
            CompletableFuture<ComparisonResult> ollamaReviewFuture =
                    CompletableFuture.supplyAsync(() ->
                            generateReview(ollama, prompt, originalGroqResult));

            groqResult = groqReviewFuture.join();
            ollamaResult = ollamaReviewFuture.join();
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

    private ComparisonResult generateReview(
            AIProvider reviewer,
            String originalPrompt,
            ComparisonResult resultReview){

        try{

            String reviewPrompt = """
                    You are reviewing another AI agent's response.

                    Original user question:
                    %s

                    Response from the other AI agent:
                    %s

                    Evaluate the response based on:
                    - Accuracy
                    - Relevance to the original question
                    - Clarity
                    - Completeness

                    Identify strengths and weaknesses.
                    Point out any factual mistakes or missing information.
                    Be objective and constructive.

                    Provide your review in a clear and structured format.
                    """.formatted(originalPrompt, resultReview.getResponse());

            String review = reviewer.generateResponse(reviewPrompt);

            return new ComparisonResult(
                    resultReview.getProvider(),
                    resultReview.getModel(),
                    resultReview.getResponse(),
                    resultReview.getError(),
                    review,
                    null
            );

        } catch (Exception ex){

            //Skriver ut vilken agent som misslyckades
            logger.error(
                    "AI review failed for provider: {}. Reason: {}",
                    reviewer.getProviderName(),
                    ex.getMessage(),
                    ex
            );

            return new ComparisonResult(
                    resultReview.getProvider(),
                    resultReview.getModel(),
                    resultReview.getResponse(),
                    resultReview.getError(),
                    null,
                    "AI review is currently unavailable!"
            );
        }

    }
}
