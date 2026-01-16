package com.gramola.backend.controller;

import com.gramola.backend.dto.PlaybackStateDto;
import com.gramola.backend.service.PlaybackService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/playback")
public class PlaybackController {

    private final PlaybackService playbackService;

    public PlaybackController(PlaybackService playbackService) {
        this.playbackService = playbackService;
    }

    @GetMapping("/state")
    public PlaybackStateDto state(Authentication auth) {
        return playbackService.getState(auth.getName());
    }

    @PostMapping("/start-playlist")
    public Map<String, Object> startPlaylist(Authentication auth, @RequestBody Map<String, String> body) {
        String name = body.getOrDefault("playlistName", "");
        String uri = body.getOrDefault("playlistUri", "");
        playbackService.startPlaylist(auth.getName(), name, uri);
        return Map.of("message", "PLAYLIST_STARTED");
    }

    // ✅ Nuevo: parar playlist
    @PostMapping("/stop-playlist")
    public Map<String, Object> stopPlaylist(Authentication auth) {
        playbackService.stopPlaylist(auth.getName());
        return Map.of("message", "PLAYLIST_STOPPED");
    }

    @PostMapping("/advance")
    public PlaybackStateDto advance(Authentication auth) {
        return playbackService.advance(auth.getName());
    }
}
