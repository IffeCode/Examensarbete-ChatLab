package org.example.chatlab.provider;

public interface AIProvider {

    //Returnerar exempelvis Ollama eller Gemini
    String getProviderName();

    //Returnerar vilken AI-modell som används.
    String getModelName();

    //Skickar en prompt till AI-modellen och returnerar svaret
    String generateResponse(String prompt);

}
