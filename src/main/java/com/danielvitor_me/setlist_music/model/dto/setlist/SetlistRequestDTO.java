package com.danielvitor_me.setlist_music.model.dto.setlist;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record SetlistRequestDTO(
    @NotBlank(message = "Nome da setlist é obrigatório")
    String name,

    @FutureOrPresent(message = "Data do evento não pode ser no passado")
    LocalDateTime eventDate
) { }
