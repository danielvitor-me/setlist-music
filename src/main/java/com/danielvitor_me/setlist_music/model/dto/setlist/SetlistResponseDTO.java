package com.danielvitor_me.setlist_music.model.dto.setlist;

import com.danielvitor_me.setlist_music.model.dto.song.SongSummaryDTO;

import java.time.LocalDateTime;
import java.util.List;

public record SetlistResponseDTO(
    Long id,
    String name,
    LocalDateTime eventDate,
    List<SongSummaryDTO> songs
) { }
