package com.gramola.backend.dto;

public class CreateCheckoutResponse {
    private String url;

    public CreateCheckoutResponse() {}

    public CreateCheckoutResponse(String url) {
        this.url = url;
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
