package org.example.chatlab.dto;

import java.util.Map;

public class ApiErrorResponse {

    //visar Statuskod
    private int status;

    private String error;

    private String message;

    private Map<String, String> validationErrors;


    // Skapar ett standardiserat API-fel.
    public ApiErrorResponse(int status, String error, String message, Map<String, String> validationErrors) {
        this.status = status;
        this.error = error;
        this.message = message;
        this.validationErrors = validationErrors;
    }


    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }
}
