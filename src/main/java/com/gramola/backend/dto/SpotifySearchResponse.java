package com.gramola.backend.dto;

import java.util.List;

public class SpotifySearchResponse {
    private List<SpotifyTrackDto> tracks;

    public SpotifySearchResponse() {}

    public SpotifySearchResponse(List<SpotifyTrackDto> tracks) {
        this.tracks = tracks;
    }

    public List<SpotifyTrackDto> getTracks() { return tracks; }
    public void setTracks(List<SpotifyTrackDto> tracks) { this.tracks = tracks; }
}
