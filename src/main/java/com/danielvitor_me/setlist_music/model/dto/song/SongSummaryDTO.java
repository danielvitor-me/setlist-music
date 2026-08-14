package com.danielvitor_me.setlist_music.model.dto.song;

import com.danielvitor_me.setlist_music.model.dto.artist.ArtistSummaryDTO;

import java.util.Set;

public record SongSummaryDTO(
        Long id,
        String title,
        Set<ArtistSummaryDTO> artists,
        String album
) { }
