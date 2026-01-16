package com.gramola.backend.dto;

public class SpotifyQueueRequest {
    private String trackUri;

    public SpotifyQueueRequest() {}

    public String getTrackUri() { return trackUri; }
    public void setTrackUri(String trackUri) { this.trackUri = trackUri; }
}
