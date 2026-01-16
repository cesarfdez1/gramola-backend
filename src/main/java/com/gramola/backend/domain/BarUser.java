package com.gramola.backend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bars", uniqueConstraints = {
        @UniqueConstraint(columnNames = "email")
})
public class BarUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String barName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean emailConfirmed = false;

    @Column(nullable = false)
    private boolean paid = false;

    @Column(nullable = false)
    private boolean enabled = false;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ✅ Spotify por bar (OAuth)
    @Column(length = 1024)
    private String spotifyRefreshToken;

    private LocalDateTime spotifyConnectedAt;

    public Long getId() { return id; }

    public String getBarName() { return barName; }
    public void setBarName(String barName) { this.barName = barName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public boolean isEmailConfirmed() { return emailConfirmed; }
    public void setEmailConfirmed(boolean emailConfirmed) { this.emailConfirmed = emailConfirmed; }

    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getSpotifyRefreshToken() { return spotifyRefreshToken; }
    public void setSpotifyRefreshToken(String spotifyRefreshToken) { this.spotifyRefreshToken = spotifyRefreshToken; }

    public LocalDateTime getSpotifyConnectedAt() { return spotifyConnectedAt; }
    public void setSpotifyConnectedAt(LocalDateTime spotifyConnectedAt) { this.spotifyConnectedAt = spotifyConnectedAt; }
}
