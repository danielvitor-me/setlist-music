package com.danielvitor_me.setlist_music.controller;

import com.danielvitor_me.setlist_music.model.dto.song.SongRequestDTO;
import com.danielvitor_me.setlist_music.model.dto.song.SongResponseDTO;
import com.danielvitor_me.setlist_music.service.SongService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    @GetMapping("/{id}")
    public ResponseEntity<SongResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(songService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<SongResponseDTO>> findAll(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String artistName,
            @RequestParam(required = false) String album,
            @RequestParam(required = false) Long artistId
    ) {
        if (title != null) return ResponseEntity.ok(songService.findByTitle(title));
        if (artistName != null) return ResponseEntity.ok(songService.findByArtist(artistName));
        if (album != null) return ResponseEntity.ok(songService.findByAlbum(album));
        if (artistId != null) return ResponseEntity.ok(songService.findSongsByArtistId(artistId));
        return ResponseEntity.ok(songService.findAll());
    }

    @PostMapping
    public ResponseEntity<SongResponseDTO> create(@RequestBody @Valid SongRequestDTO dto) {
        SongResponseDTO created = songService.create(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SongResponseDTO> update(
            @PathVariable Long id,
            @RequestBody @Valid SongRequestDTO dto) {
        return ResponseEntity.ok(songService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SongResponseDTO> delete(@PathVariable Long id) {
        songService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
