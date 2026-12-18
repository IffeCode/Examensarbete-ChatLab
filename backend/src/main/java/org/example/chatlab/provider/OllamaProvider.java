package org.example.chatlab.provider;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class OllamaProvider implements AIProvider{

    private final RestClient restClient;
    private final String modelName;

    public OllamaProvider(
            @Value("${ollama.base-url:http://localhost:11434}") String baseUrl,
            @Value("${ollama.model:qwen2.5:1.5b}") String modelName) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();

        this.modelName = modelName;
    }

    @Override
    public String getProviderName() {
        return "Ollama";
    }

    @Override
    public String getModelName(){
        return modelName;
    }

    @Override
    public String generateResponse(String prompt) {

        Map<?, ?> response = restClient.post()
                .uri("/api/generate")
                .body(Map.of(
                        "model", modelName,
                        "prompt", prompt,
                        "stream", false
                ))
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("response") == null) {
            throw new IllegalStateException("Ollama returned an empty response");
        }

        return response.get("response").toString();
    }



}
