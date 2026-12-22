package org.example.chatlab.provider;

import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GroqProvider implements AIProvider {

    //LangChain4j ansluts via Groqs API
    private final OpenAiChatModel chatModel;

    private final String modelName;

    public GroqProvider(OpenAiChatModel chatModel,
                        @Value("${langchain4j.open-ai.chat-model.model-name}") String modelName) {
        this.chatModel = chatModel;
        this.modelName = modelName;
    }

    @Override
    public String getProviderName() {
        return "Groq";
    }

    @Override
    public String getModelName() {
        return modelName;
    }

    @Override
    public String generateResponse(String prompt) {

        // Skickar användarens meddelande till Groq och returnerar svaret.
        return chatModel.chat(prompt);
    }


}
