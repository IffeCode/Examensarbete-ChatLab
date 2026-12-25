package org.example.chatlab.dto;

public class ComparisonResult {

    private String provider;

    private String model;

    private String response;

    //Felmeddelande om AI-agenten inte kunde generera ett svar
    private String error;

    // Konstruktor som skapar ett komplett resultat från en AI-agent. Vid lyckad svar
    public ComparisonResult(String provider, String model, String response) {
        this.provider = provider;
        this.model = model;
        this.response = response;
        this.error = null;
    }

    //Konstruktor för ett misslyckat aI-resultat
    public ComparisonResult(String provider, String model,
                            String response, String error) {
        this.provider = provider;
        this.model = model;
        this.response = response;
        this.error = error;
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

    public String getError() {
        return error;
    }
}
