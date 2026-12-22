package org.example.chatlab.dto;

public class ComparisonResult {

    private String provider;

    private String model;

    private String response;

    // Konstruktor som skapar ett komplett resultat från en AI-agent.
    public ComparisonResult(String provider, String model, String response) {
        this.provider = provider;
        this.model = model;
        this.response = response;
    }

    public String getProvider() {
        return provider;
    }

    public String getModel() {
        return model;
    }

    public String getResponse() {
        return response;
    }
}
