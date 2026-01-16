package com.gramola.backend.dto;

public class SpotifyAuthUrlResponse {
    private String url;

    public SpotifyAuthUrlResponse() {}

    public SpotifyAuthUrlResponse(String url) {
        this.url = url;
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
