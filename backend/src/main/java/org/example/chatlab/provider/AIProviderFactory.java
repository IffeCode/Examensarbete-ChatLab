package org.example.chatlab.provider;

import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AIProviderFactory {

    // Lagrar tillgängliga AI-leverantörer med ett enkelt namn som nyckel.
    private final Map<String, AIProvider> providers;

    //Injicerar de två registreade AI-leverantörerna
    public AIProviderFactory(
            OllamaProvider ollamaProvider,
            GeminiProvider geminiProvider,
            GroqProvider groqProvider) {

        // Kopplar användarens val till rätt AI-leverantör.
        this.providers = Map.of(
                "ollama", ollamaProvider,
                "gemini", geminiProvider,
                "groq", groqProvider
        );
    }


    public AIProvider getProvider(String providerName) {

        AIProvider provider = providers.get(providerName.toLowerCase());

        //Om användaren anger en leverantör som inte finns, avbryts funktionen
        if (provider == null) {
            throw new IllegalArgumentException(
                    "No such provider " + providerName);
        }

        return provider;


    }


}
