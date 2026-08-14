package com.danielvitor_me.setlist_music.service;

import com.danielvitor_me.setlist_music.exception.ResourceNotFoundException;
import com.danielvitor_me.setlist_music.model.dto.artist.ArtistSummaryDTO;
import com.danielvitor_me.setlist_music.model.dto.song.SongRequestDTO;
import com.danielvitor_me.setlist_music.model.dto.song.SongResponseDTO;
import com.danielvitor_me.setlist_music.model.entity.Artist;
import com.danielvitor_me.setlist_music.model.entity.Song;
import com.danielvitor_me.setlist_music.repository.ArtistRepository;
import com.danielvitor_me.setlist_music.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SongService {

    private final SongRepository songRepository;
    private final ArtistRepository artistRepository;

    @Transactional(readOnly = true)
    public SongResponseDTO findById(Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Música com o id " + id + " não encontrada"));
        return toResponseDTO(song);
    }

    @Transactional(readOnly = true)
    public List<SongResponseDTO> findAll() {
        return songRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SongResponseDTO> findByTitle(String title) {
        return songRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SongResponseDTO> findByArtist(String name) {
        return songRepository.findByArtists_NameContainingIgnoreCase(name).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SongResponseDTO> findByAlbum(String album) {
        return songRepository.findByAlbumContainingIgnoreCase(album).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SongResponseDTO> findSongsByArtistId(Long artistId) {
        Artist artist = artistRepository.findById(artistId)
                .orElseThrow(() -> new ResourceNotFoundException("Artista com o id " + artistId + " não encontrado"));

        return songRepository.findSongsByArtistId(artistId).stream()
                .map(this::toResponseDTO).
                toList();
    }

    @Transactional
    public SongResponseDTO create(SongRequestDTO dto) {
        Set<Artist> artists = resolveArtists(dto.artistIds());

        Song song = Song.builder()
                .title(dto.title())
                .album(dto.album())
                .durationSeconds(dto.durationSeconds())
                .bpm(dto.bpm())
                .artists(artists)
                .build();

        return toResponseDTO(songRepository.save(song));
    }

    @Transactional
    public SongResponseDTO update(Long id, SongRequestDTO dto) {
        Song song = songRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Música com o id " + id + " não encontrada")
        );

        song.setTitle(dto.title());
        song.setAlbum(dto.album());
        song.setDurationSeconds(dto.durationSeconds());
        song.setBpm(dto.bpm());
        song.setArtists(resolveArtists(dto.artistIds()));

        return toResponseDTO(songRepository.save(song));
    }

    @Transactional
    public void delete(Long id) {
        if (!songRepository.existsById(id)) {
            throw new ResourceNotFoundException("Música com o id " + id + " não encontrada");
        }
        songRepository.deleteById(id);
    }

    private SongResponseDTO toResponseDTO(Song song) {
        Set<ArtistSummaryDTO> artistsDTOs = song.getArtists().stream().map(
                a -> new ArtistSummaryDTO(a.getId(), a.getName())).collect(Collectors.toSet());

        return new SongResponseDTO(
                song.getId(),
                song.getTitle(),
                song.getAlbum(),
                song.getDurationSeconds(),
                song.getBpm(),
                artistsDTOs
        );
    }

    private Set<Artist> resolveArtists(Set<Long> artistIds) {
        Set<Artist> artists = new HashSet<>(artistRepository.findAllById(artistIds));
        if (artists.size() < artistIds.size()) {
            throw new ResourceNotFoundException("Um ou mais artista não encontrados");
        }
        return artists;
    }
}