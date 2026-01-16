package com.gramola.backend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "song_requests")
public class SongRequest {

    public enum Status {
        PENDING_PAYMENT,
        PAID,
        PLAYING,
        PLAYED,
        CANCELED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private BarUser bar;

    @Column(nullable = false, length = 400)
    private String trackUri;

    @Column(nullable = false, length = 200)
    private String trackName;

    @Column(nullable = false, length = 200)
    private String trackArtist;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING_PAYMENT;

    // Stripe checkout session id for this song payment
    @Column(nullable = true, unique = true)
    private String providerSessionId;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime paidAt;
    private LocalDateTime playingAt;
    private LocalDateTime playedAt;

    public SongRequest() {}

    public Long getId() { return id; }

    public BarUser getBar() { return bar; }
    public void setBar(BarUser bar) { this.bar = bar; }

    public String getTrackUri() { return trackUri; }
    public void setTrackUri(String trackUri) { this.trackUri = trackUri; }

    public String getTrackName() { return trackName; }
    public void setTrackName(String trackName) { this.trackName = trackName; }

    public String getTrackArtist() { return trackArtist; }
    public void setTrackArtist(String trackArtist) { this.trackArtist = trackArtist; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getProviderSessionId() { return providerSessionId; }
    public void setProviderSessionId(String providerSessionId) { this.providerSessionId = providerSessionId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    public LocalDateTime getPlayingAt() { return playingAt; }
    public void setPlayingAt(LocalDateTime playingAt) { this.playingAt = playingAt; }

    public LocalDateTime getPlayedAt() { return playedAt; }
    public void setPlayedAt(LocalDateTime playedAt) { this.playedAt = playedAt; }
}
