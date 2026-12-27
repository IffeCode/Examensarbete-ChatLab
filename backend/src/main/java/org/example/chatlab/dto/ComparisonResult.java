package org.example.chatlab.dto;

public class ComparisonResult {

    private String provider;

    private String model;

    private String response;

    //Felmeddelande om AI-agenten inte kunde generera ett svar
    private String error;

    private String review;

    private String reviewError;

    // Konstruktor som skapar ett komplett resultat från en AI-agent. Vid lyckad svar
    public ComparisonResult(String provider, String model, String response) {
        this.provider = provider;
        this.model = model;
        this.response = response;
        this.error = null;
        this.review = null;
        this.reviewError = null;
    }

    //Konstruktor för ett misslyckat aI-resultat
    public ComparisonResult(String provider, String model,
                            String response, String error) {
        this.provider = provider;
        this.model = model;
        this.response = response;
        this.error = error;
        this.review = null;
        this.reviewError = null;
    }

    public ComparisonResult(String provider, String model, String response,
                            String error, String review, String reviewError) {
        this.provider = provider;
        this.model = model;
        this.response = response;
        this.error = error;
        this.review = review;
        this.reviewError = reviewError;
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

    public String getReview() {
        return review;
    }

    public String getReviewError() {
        return reviewError;
    }
}
