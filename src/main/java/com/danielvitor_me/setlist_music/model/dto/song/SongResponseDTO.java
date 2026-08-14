package com.danielvitor_me.setlist_music.model.dto.song;

import com.danielvitor_me.setlist_music.model.dto.artist.ArtistSummaryDTO;

import java.util.Set;

public record SongResponseDTO(
        Long id,
        String title,
        String album,
        Integer durationSeconds,
        Integer bpm,
        Set<ArtistSummaryDTO> artists
) { }
