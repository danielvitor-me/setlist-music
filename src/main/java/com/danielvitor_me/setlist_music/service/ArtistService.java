package com.danielvitor_me.setlist_music.service;

import com.danielvitor_me.setlist_music.exception.ResourceNotFoundException;
import com.danielvitor_me.setlist_music.model.dto.artist.ArtistRequestDTO;
import com.danielvitor_me.setlist_music.model.dto.artist.ArtistResponseDTO;
import com.danielvitor_me.setlist_music.model.dto.artist.ArtistSummaryDTO;
import com.danielvitor_me.setlist_music.model.dto.song.SongSummaryDTO;
import com.danielvitor_me.setlist_music.model.entity.Artist;
import com.danielvitor_me.setlist_music.repository.ArtistRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistRepository artistRepository;

    @Transactional(readOnly = true)
    public ArtistResponseDTO findById(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Artista com o id " + id + " não encontrado"));
        return toResponseDTO(artist);
    }

    @Transactional(readOnly = true)
    public List<ArtistResponseDTO> findAll() {
        return artistRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ArtistResponseDTO> findByName(String name) {
        return artistRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ArtistResponseDTO> findBySongTitle(String title) {
        return artistRepository.findBySongs_TitleContainingIgnoreCase(title).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public ArtistResponseDTO create(ArtistRequestDTO dto) {
        Artist artist = Artist.builder()
                .name(dto.name())
                .build();

        return toResponseDTO(artistRepository.save(artist));
    }

    @Transactional
    public ArtistResponseDTO update(Long id, ArtistRequestDTO dto) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Artista com o id " + id + " não encontrado"));
        artist.setName(dto.name());
        return toResponseDTO(artistRepository.save(artist));
    }

    @Transactional
    public void delete(Long id) {
        if (!artistRepository.existsById(id)) {
            throw new ResourceNotFoundException("Artista com o id " + id + " não encontrado");
        }
        artistRepository.deleteById(id);
    }

    private ArtistResponseDTO toResponseDTO(Artist artist) {
        List<SongSummaryDTO> songsDTOs = artist.getSongs().stream().map(
                s -> new SongSummaryDTO(
                        s.getId(),
                        s.getTitle(),
                        s.getArtists().stream().map(
                                a -> new ArtistSummaryDTO(a.getId(), a.getName())
                        ).collect(Collectors.toSet()),
                        s.getAlbum()
                )
        ).toList();

        return new ArtistResponseDTO(
                artist.getId(),
                artist.getName(),
                songsDTOs
        );
    }
}