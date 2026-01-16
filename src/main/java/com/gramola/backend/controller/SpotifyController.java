package com.gramola.backend.controller;

import com.gramola.backend.domain.BarUser;
import com.gramola.backend.domain.UserToken;
import com.gramola.backend.dto.*;
import com.gramola.backend.repository.BarUserRepository;
import com.gramola.backend.repository.UserTokenRepository;
import com.gramola.backend.service.SpotifyService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/spotify")
public class SpotifyController {

    private final BarUserRepository barRepo;
    private final UserTokenRepository tokenRepo;
    private final SpotifyService spotify;

    @Value("${app.front.spotify-success-url}")
    private String spotifySuccessUrl;

    @Value("${app.front.spotify-error-url}")
    private String spotifyErrorUrl;

    public SpotifyController(BarUserRepository barRepo, UserTokenRepository tokenRepo, SpotifyService spotify) {
        this.barRepo = barRepo;
        this.tokenRepo = tokenRepo;
        this.spotify = spotify;
    }

    // 1) El bar logueado pide URL de autorización
    @GetMapping("/connect")
    public SpotifyAuthUrlResponse connect(Authentication auth) {
        BarUser bar = barRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Bar not found"));

        // state token (10 min)
        String state = UUID.randomUUID().toString();
        UserToken st = new UserToken(bar, state, UserToken.TokenType.SPOTIFY_STATE, LocalDateTime.now().plusMinutes(10));
        tokenRepo.save(st);

        String url = spotify.buildAuthorizeUrl(state);
        return new SpotifyAuthUrlResponse(url);
    }

    // 2) Callback público desde Spotify
    @GetMapping("/callback")
    public void callback(@RequestParam("code") String code,
                         @RequestParam("state") String state,
                         HttpServletResponse response) throws IOException {

        try {
            UserToken t = tokenRepo.findByTokenAndType(state, UserToken.TokenType.SPOTIFY_STATE)
                    .orElseThrow(() -> new RuntimeException("Invalid state"));

            if (t.getExpiresAt().isBefore(LocalDateTime.now()))
                throw new RuntimeException("State expired");

            BarUser bar = t.getBar();

            SpotifyService.TokenPair pair = spotify.exchangeCode(code);

            bar.setSpotifyRefreshToken(pair.refreshToken());
            bar.setSpotifyConnectedAt(LocalDateTime.now());
            barRepo.save(bar);

            tokenRepo.delete(t);

            response.sendRedirect(spotifySuccessUrl);
        } catch (Exception ex) {
            response.sendRedirect(spotifyErrorUrl);
        }
    }

    @GetMapping("/status")
    public Map<String, Object> status(Authentication auth) {
        BarUser bar = barRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Bar not found"));

        return Map.of(
                "connected", bar.getSpotifyRefreshToken() != null && !bar.getSpotifyRefreshToken().isBlank(),
                "paid", bar.isPaid(),
                "enabled", bar.isEnabled()
        );
    }

    @GetMapping("/search")
    public SpotifySearchResponse search(@RequestParam("q") String q, Authentication auth) throws Exception {
        BarUser bar = barRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Bar not found"));

        if (bar.getSpotifyRefreshToken() == null || bar.getSpotifyRefreshToken().isBlank())
            throw new RuntimeException("Spotify not connected");

        String access = spotify.refreshAccessToken(bar.getSpotifyRefreshToken());

        var json = spotify.searchTracksRaw(access, q);
        var items = json.path("tracks").path("items");

        List<SpotifyTrackDto> tracks = new ArrayList<>();
        for (var it : items) {
            String id = it.path("id").asText();
            String name = it.path("name").asText();
            String uri = it.path("uri").asText();
            String album = it.path("album").path("name").asText();

            String artist = "";
            var artists = it.path("artists");
            if (artists.isArray() && artists.size() > 0) {
                artist = artists.get(0).path("name").asText();
            }

            String imageUrl = null;
            var images = it.path("album").path("images");
            if (images.isArray() && images.size() > 0) {
                imageUrl = images.get(0).path("url").asText();
            }

            tracks.add(new SpotifyTrackDto(id, name, artist, album, uri, imageUrl));
        }

        return new SpotifySearchResponse(tracks);
    }

    @PostMapping("/queue")
    public Map<String, Object> addToQueue(@RequestBody SpotifyQueueRequest req, Authentication auth) throws Exception {
        BarUser bar = barRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Bar not found"));

        if (!bar.isPaid()) {
            throw new RuntimeException("Payment required to add to queue");
        }

        if (bar.getSpotifyRefreshToken() == null || bar.getSpotifyRefreshToken().isBlank())
            throw new RuntimeException("Spotify not connected");

        if (req.getTrackUri() == null || req.getTrackUri().isBlank())
            throw new RuntimeException("trackUri is required");

        String access = spotify.refreshAccessToken(bar.getSpotifyRefreshToken());
        spotify.addToQueue(access, req.getTrackUri());

        return Map.of("ok", true);
    }
}
