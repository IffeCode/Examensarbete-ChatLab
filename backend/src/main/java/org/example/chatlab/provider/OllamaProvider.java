package org.example.chatlab.provider;


import dev.langchain4j.model.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class OllamaProvider implements AIProvider{

    private final OllamaChatModel chatModel;
    private final String modelName;

    public OllamaProvider(
            OllamaChatModel chatModel,
            @Value("${langchain4j.ollama.chat-model.model-name}") String modelName) {

        this.chatModel = chatModel;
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

        return chatModel.chat(prompt);
    }



}
