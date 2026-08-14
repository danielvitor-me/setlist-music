package com.danielvitor_me.setlist_music.controller;

import com.danielvitor_me.setlist_music.model.dto.artist.ArtistRequestDTO;
import com.danielvitor_me.setlist_music.model.dto.artist.ArtistResponseDTO;
import com.danielvitor_me.setlist_music.service.ArtistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping("/{id}")
    public ResponseEntity<ArtistResponseDTO> findById(@Valid @PathVariable Long id) {
        return ResponseEntity.ok(artistService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<ArtistResponseDTO>> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String songTitle
    ) {
        if (name != null) return ResponseEntity.ok(artistService.findByName(name));
        if (songTitle != null) return ResponseEntity.ok(artistService.findBySongTitle(songTitle));
        return ResponseEntity.ok(artistService.findAll());
    }

    @PostMapping
    public ResponseEntity<ArtistResponseDTO> create(@RequestBody @Valid ArtistRequestDTO dto) {
        ArtistResponseDTO created = artistService.create(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArtistResponseDTO> update(
            @PathVariable Long id,
            @RequestBody @Valid ArtistRequestDTO dto
    ) {
        return ResponseEntity.ok(artistService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ArtistResponseDTO> delete(@PathVariable Long id) {
        artistService.delete(id);
        return ResponseEntity.noContent().build();
    }
}