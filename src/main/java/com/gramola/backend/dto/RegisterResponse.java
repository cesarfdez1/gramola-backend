package com.gramola.backend.dto;

public class RegisterResponse {

    private String message;
    private String confirmationToken;

    public RegisterResponse() {
    }

    public RegisterResponse(String message, String confirmationToken) {
        this.message = message;
        this.confirmationToken = confirmationToken;
    }

    public String getMessage() {
        return message;
    }

    public String getConfirmationToken() {
        return confirmationToken;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setConfirmationToken(String confirmationToken) {
        this.confirmationToken = confirmationToken;
    }
}
