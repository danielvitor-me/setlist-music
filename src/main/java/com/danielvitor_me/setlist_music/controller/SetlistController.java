package com.danielvitor_me.setlist_music.controller;

import com.danielvitor_me.setlist_music.model.dto.setlist.SetlistRequestDTO;
import com.danielvitor_me.setlist_music.model.dto.setlist.SetlistResponseDTO;
import com.danielvitor_me.setlist_music.service.SetlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/setlists")
@RequiredArgsConstructor
public class SetlistController {

    private final SetlistService setlistService;

    @GetMapping("/{id}")
    public ResponseEntity<SetlistResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(setlistService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<SetlistResponseDTO>> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String songTitle,
            @RequestParam(required = false) String artistName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        if (name != null) return ResponseEntity.ok(setlistService.findByName(name));
        if (songTitle != null) return ResponseEntity.ok(setlistService.findBySongTitle(songTitle));
        if (artistName != null) return ResponseEntity.ok(setlistService.findBySongArtistName(artistName));
        if (start != null && end != null) return ResponseEntity.ok(setlistService.findByDateBetween(start, end));
        return ResponseEntity.ok(setlistService.findAll());
    }

    @PostMapping
    public ResponseEntity<SetlistResponseDTO> create(@RequestBody @Valid SetlistRequestDTO dto) {
        SetlistResponseDTO created = setlistService.create(dto);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SetlistResponseDTO> update(
            @PathVariable Long id,
            @RequestBody @Valid SetlistRequestDTO dto) {
        return ResponseEntity.ok(setlistService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SetlistResponseDTO> delete(@PathVariable Long id) {
        setlistService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/songs/{songId}")
    public ResponseEntity<SetlistResponseDTO> addSong(
            @PathVariable Long id,
            @PathVariable Long songId
    ) {
        return ResponseEntity.ok(setlistService.addSong(id, songId));
    }

    @DeleteMapping("/{id}/songs/{songId}")
    public ResponseEntity<SetlistResponseDTO> removeSong(
            @PathVariable Long id,
            @PathVariable Long songId
    ) {
        return ResponseEntity.ok(setlistService.removeSong(id, songId));
    }

    @PutMapping("/{id}/songs/reorder")
    public ResponseEntity<SetlistResponseDTO> reorder(
            @PathVariable Long id,
            @RequestBody List<Long> orderedIds
    ) {
        return ResponseEntity.ok(setlistService.reorder(id, orderedIds));
    }
}