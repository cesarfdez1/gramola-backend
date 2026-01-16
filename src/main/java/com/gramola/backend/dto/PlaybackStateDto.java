package com.gramola.backend.dto;

import java.util.List;

public class PlaybackStateDto {
    public boolean playlistActive;
    public String playlistName;
    public String playlistUri;

    public SongRequestDto nowPlaying;
    public List<SongRequestDto> queue;
    public List<SongRequestDto> history;

    public PlaybackStateDto() {}
}
