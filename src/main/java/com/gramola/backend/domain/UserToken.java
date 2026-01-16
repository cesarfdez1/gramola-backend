package com.gramola.backend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_tokens")
public class UserToken {

    // ✅ añadimos SPOTIFY_STATE
    public enum TokenType { CONFIRM, RESET, PAYMENT, SPOTIFY_STATE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private BarUser bar;

    @Column(unique = true, nullable = false)
    private String token;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TokenType type;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    public UserToken() {}

    public UserToken(BarUser bar, String token, TokenType type, LocalDateTime expiresAt) {
        this.bar = bar;
        this.token = token;
        this.type = type;
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }

    public BarUser getBar() { return bar; }
    public void setBar(BarUser bar) { this.bar = bar; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public TokenType getType() { return type; }
    public void setType(TokenType type) { this.type = type; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
