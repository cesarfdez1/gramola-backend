package com.gramola.backend.service;

import com.gramola.backend.domain.BarPlaybackState;
import com.gramola.backend.domain.BarUser;
import com.gramola.backend.domain.SongRequest;
import com.gramola.backend.dto.PlaybackStateDto;
import com.gramola.backend.dto.SongRequestDto;
import com.gramola.backend.repository.BarPlaybackStateRepository;
import com.gramola.backend.repository.BarUserRepository;
import com.gramola.backend.repository.SongRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PlaybackService {

    private final BarUserRepository barRepo;
    private final BarPlaybackStateRepository playbackRepo;
    private final SongRequestRepository songRepo;

    public PlaybackService(
            BarUserRepository barRepo,
            BarPlaybackStateRepository playbackRepo,
            SongRequestRepository songRepo
    ) {
        this.barRepo = barRepo;
        this.playbackRepo = playbackRepo;
        this.songRepo = songRepo;
    }

    @Transactional
    public void startPlaylist(String barEmail, String playlistName, String playlistUri) {
        BarUser bar = barRepo.findByEmail(barEmail).orElseThrow(() -> new RuntimeException("Bar not found"));

        BarPlaybackState st = playbackRepo.findByBar(bar).orElse(null);
        if (st == null) {
            st = new BarPlaybackState();
            st.setBar(bar);
        }

        st.setPlaylistName((playlistName == null || playlistName.isBlank()) ? "Playlist del bar" : playlistName.trim());
        st.setPlaylistUri((playlistUri == null || playlistUri.isBlank()) ? null : playlistUri.trim());
        st.setPlaylistActive(true);
        st.setStartedAt(LocalDateTime.now());
        playbackRepo.save(st);
    }

    // ✅ Nuevo: parar la playlist (simulación de “cerrar el bar” o detener reproducción)
    @Transactional
    public void stopPlaylist(String barEmail) {
        BarUser bar = barRepo.findByEmail(barEmail).orElseThrow(() -> new RuntimeException("Bar not found"));

        BarPlaybackState st = playbackRepo.findByBar(bar).orElse(null);
        if (st == null) {
            // si no existe, no hacemos nada (no hay playlist iniciada)
            return;
        }

        st.setPlaylistActive(false);
        playbackRepo.save(st);
    }

    @Transactional(readOnly = true)
    public PlaybackStateDto getState(String barEmail) {
        BarUser bar = barRepo.findByEmail(barEmail).orElseThrow(() -> new RuntimeException("Bar not found"));

        BarPlaybackState st = playbackRepo.findByBar(bar).orElse(null);

        SongRequest nowPlaying = songRepo.findFirstByBarAndStatus(bar, SongRequest.Status.PLAYING).orElse(null);
        List<SongRequest> queue = songRepo.findByBarAndStatusOrderByIdAsc(bar, SongRequest.Status.PAID);

        // historico: ultimas 20 PLAYED
        List<SongRequest> history = songRepo.findTop20ByBarAndStatusOrderByPlayedAtDesc(bar, SongRequest.Status.PLAYED);

        PlaybackStateDto dto = new PlaybackStateDto();
        dto.playlistActive = (st != null && st.isPlaylistActive());
        dto.playlistName = (st != null ? st.getPlaylistName() : null);
        dto.playlistUri = (st != null ? st.getPlaylistUri() : null);

        dto.nowPlaying = (nowPlaying != null) ? toDto(nowPlaying) : null;
        dto.queue = queue.stream().map(this::toDto).toList();
        dto.history = history.stream().map(this::toDto).toList();
        return dto;
    }

    @Transactional
    public PlaybackStateDto advance(String barEmail) {
        BarUser bar = barRepo.findByEmail(barEmail).orElseThrow(() -> new RuntimeException("Bar not found"));

        // 1) Si hay PLAYING, pasa a PLAYED
        SongRequest playing = songRepo.findFirstByBarAndStatus(bar, SongRequest.Status.PLAYING).orElse(null);
        if (playing != null) {
            playing.setStatus(SongRequest.Status.PLAYED);
            playing.setPlayedAt(LocalDateTime.now());
            songRepo.save(playing);
        }

        // 2) Primera PAID -> PLAYING
        SongRequest next = songRepo.findFirstByBarAndStatusOrderByIdAsc(bar, SongRequest.Status.PAID).orElse(null);
        if (next != null) {
            next.setStatus(SongRequest.Status.PLAYING);
            songRepo.save(next);
        }

        return getState(barEmail);
    }

    private SongRequestDto toDto(SongRequest s) {
        SongRequestDto d = new SongRequestDto();
        d.setId(s.getId());
        d.setTrackName(s.getTrackName());
        d.setTrackArtist(s.getTrackArtist());
        d.setTrackUri(s.getTrackUri());
        d.setStatus(s.getStatus().name());
        d.setCreatedAt(s.getCreatedAt());
        d.setPaidAt(s.getPaidAt());
        d.setPlayedAt(s.getPlayedAt());
        return d;
    }
}
