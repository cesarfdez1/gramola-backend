package com.gramola.backend.dto;

import java.time.LocalDateTime;

public class SongRequestDto {
    private Long id;
    private String trackName;
    private String trackArtist;
    private String trackUri;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private LocalDateTime playedAt;

    public SongRequestDto() {}

    public SongRequestDto(Long id, String trackName, String trackArtist, String trackUri,
                          String status, LocalDateTime createdAt, LocalDateTime paidAt, LocalDateTime playedAt) {
        this.id = id;
        this.trackName = trackName;
        this.trackArtist = trackArtist;
        this.trackUri = trackUri;
        this.status = status;
        this.createdAt = createdAt;
        this.paidAt = paidAt;
        this.playedAt = playedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTrackName() { return trackName; }
    public void setTrackName(String trackName) { this.trackName = trackName; }

    public String getTrackArtist() { return trackArtist; }
    public void setTrackArtist(String trackArtist) { this.trackArtist = trackArtist; }

    public String getTrackUri() { return trackUri; }
    public void setTrackUri(String trackUri) { this.trackUri = trackUri; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    public LocalDateTime getPlayedAt() { return playedAt; }
    public void setPlayedAt(LocalDateTime playedAt) { this.playedAt = playedAt; }
}
