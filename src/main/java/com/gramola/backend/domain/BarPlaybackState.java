package com.gramola.backend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bar_playback_state")
public class BarPlaybackState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    private BarUser bar;

    @Column(nullable = true)
    private String playlistName;

    @Column(nullable = true)
    private String playlistUri;

    @Column(nullable = false)
    private boolean playlistActive = false;

    @Column(nullable = true)
    private LocalDateTime startedAt;

    public BarPlaybackState() {}

    public Long getId() { return id; }

    public BarUser getBar() { return bar; }
    public void setBar(BarUser bar) { this.bar = bar; }

    public String getPlaylistName() { return playlistName; }
    public void setPlaylistName(String playlistName) { this.playlistName = playlistName; }

    public String getPlaylistUri() { return playlistUri; }
    public void setPlaylistUri(String playlistUri) { this.playlistUri = playlistUri; }

    public boolean isPlaylistActive() { return playlistActive; }
    public void setPlaylistActive(boolean playlistActive) { this.playlistActive = playlistActive; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
}
