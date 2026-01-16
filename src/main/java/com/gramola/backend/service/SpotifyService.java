package com.gramola.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gramola.backend.domain.BarUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class SpotifyService {

    private static final Logger log = LoggerFactory.getLogger(SpotifyService.class);

    @Value("${app.spotify.client-id}")
    private String clientId;

    @Value("${app.spotify.client-secret}")
    private String clientSecret;

    @Value("${app.spotify.redirect-uri}")
    private String redirectUri;

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper om = new ObjectMapper();

    public String buildAuthorizeUrl(String state) {
        String scopes = String.join(" ",
                "user-read-playback-state",
                "user-modify-playback-state",
                "user-read-currently-playing"
        );

        return "https://accounts.spotify.com/authorize" +
                "?response_type=code" +
                "&client_id=" + url(clientId) +
                "&scope=" + url(scopes) +
                "&redirect_uri=" + url(redirectUri) +
                "&state=" + url(state);
    }

    // Intercambia code por access + refresh
    public TokenPair exchangeCode(String code) throws Exception {
        String auth = Base64.getEncoder().encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", "Basic " + auth);

        String body = "grant_type=authorization_code" +
                "&code=" + url(code) +
                "&redirect_uri=" + url(redirectUri);

        ResponseEntity<String> resp = rest.exchange(
                "https://accounts.spotify.com/api/token",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                String.class
        );

        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Spotify token exchange failed: " + resp.getStatusCode());
        }

        JsonNode json = om.readTree(resp.getBody());
        String access = json.path("access_token").asText(null);
        String refresh = json.path("refresh_token").asText(null);

        if (access == null || refresh == null) {
            throw new RuntimeException("Spotify token exchange did not return tokens");
        }

        return new TokenPair(access, refresh);
    }

    // Usa refresh_token para obtener access token
    public String refreshAccessToken(String refreshToken) throws Exception {
        String auth = Base64.getEncoder().encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", "Basic " + auth);

        String body = "grant_type=refresh_token" +
                "&refresh_token=" + url(refreshToken);

        ResponseEntity<String> resp = rest.exchange(
                "https://accounts.spotify.com/api/token",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                String.class
        );

        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Spotify refresh failed: " + resp.getStatusCode());
        }

        JsonNode json = om.readTree(resp.getBody());
        String access = json.path("access_token").asText(null);

        if (access == null) throw new RuntimeException("Spotify refresh did not return access_token");
        return access;
    }

    // Search tracks
    public JsonNode searchTracksRaw(String accessToken, String q) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        String url = "https://api.spotify.com/v1/search?type=track&limit=10&q=" + url(q);

        ResponseEntity<String> resp = rest.exchange(
                url,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        if (!resp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Spotify search failed: " + resp.getStatusCode());
        }

        return om.readTree(resp.getBody());
    }

    // Add to queue
    public void addToQueue(String accessToken, String trackUri) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        String url = "https://api.spotify.com/v1/me/player/queue?uri=" + url(trackUri);

        ResponseEntity<String> resp = rest.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(headers),
                String.class
        );

        if (!resp.getStatusCode().is2xxSuccessful() && resp.getStatusCodeValue() != 204) {
            throw new RuntimeException("Spotify addToQueue failed: " + resp.getStatusCode());
        }
    }

    private String url(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    public record TokenPair(String accessToken, String refreshToken) {}
}
