package com.danielvitor_me.setlist_music.model.dto.artist;

import jakarta.validation.constraints.NotBlank;

public record ArtistRequestDTO(
        @NotBlank(message = "Nome do artista é obrigatório")
        String name
) { }