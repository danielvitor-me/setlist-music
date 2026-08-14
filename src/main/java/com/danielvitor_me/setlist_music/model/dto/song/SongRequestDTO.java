package com.danielvitor_me.setlist_music.model.dto.song;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record SongRequestDTO(
        @NotBlank(message = "Título do artista é obrigatório")
        String title,

        String album,

        @Positive(message = "Duração deve ser um valor positivo")
        Integer durationSeconds,

        @Positive(message = "BPM deve ser um valor positivo")
        Integer bpm,

        @NotEmpty(message = "A música deve ter pelo menos um artista")
        Set<Long> artistIds
) { }