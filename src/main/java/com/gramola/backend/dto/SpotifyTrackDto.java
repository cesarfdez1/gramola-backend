package com.gramola.backend.dto;

public class SpotifyTrackDto {
    private String id;
    private String name;
    private String artist;
    private String album;
    private String uri;
    private String imageUrl;

    public SpotifyTrackDto() {}

    public SpotifyTrackDto(String id, String name, String artist, String album, String uri, String imageUrl) {
        this.id = id;
        this.name = name;
        this.artist = artist;
        this.album = album;
        this.uri = uri;
        this.imageUrl = imageUrl;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public String getUri() { return uri; }
    public void setUri(String uri) { this.uri = uri; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
