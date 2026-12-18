package org.example.chatlab.provider;

import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GeminiProvider implements AIProvider{

    private final GoogleAiGeminiChatModel chatModel;
    private final String modelName;

    public GeminiProvider(
            GoogleAiGeminiChatModel chatModel,
            @Value("${langchain4j.google-ai-gemini.chat-model.model-name}") String modelName) {

        this.chatModel = chatModel;
        this.modelName = modelName;
    }

    @Override
    public String getProviderName() {
        return "Gemini";
    }

    @Override
    public String getModelName() {
        return modelName;
    }

    @Override
    public String generateResponse(String prompt) {

        return chatModel.chat(prompt);
    }


}
