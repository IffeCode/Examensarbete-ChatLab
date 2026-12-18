package org.example.chatlab.dto;

public class ChatResponse {

    private String response;
    private String provider;
    private String model;

    public ChatResponse() {
    }

    public ChatResponse(String response, String provider, String model) {
        this.response = response;
        this.provider = provider;
        this.model = model;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}
