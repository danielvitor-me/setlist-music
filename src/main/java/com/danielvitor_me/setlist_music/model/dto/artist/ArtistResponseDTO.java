package com.danielvitor_me.setlist_music.model.dto.artist;

import com.danielvitor_me.setlist_music.model.dto.song.SongSummaryDTO;

import java.util.List;

public record ArtistResponseDTO(
        Long id,
        String name,
        List<SongSummaryDTO> songs
) {
}
