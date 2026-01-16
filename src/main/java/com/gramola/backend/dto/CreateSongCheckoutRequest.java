package com.gramola.backend.dto;

public class CreateSongCheckoutRequest {
    private String trackUri;
    private String trackName;
    private String trackArtist;

    public CreateSongCheckoutRequest() {}

    public String getTrackUri() { return trackUri; }
    public void setTrackUri(String trackUri) { this.trackUri = trackUri; }

    public String getTrackName() { return trackName; }
    public void setTrackName(String trackName) { this.trackName = trackName; }

    public String getTrackArtist() { return trackArtist; }
    public void setTrackArtist(String trackArtist) { this.trackArtist = trackArtist; }
}
