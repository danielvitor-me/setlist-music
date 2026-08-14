package com.danielvitor_me.setlist_music.service;

import com.danielvitor_me.setlist_music.exception.BusinessException;
import com.danielvitor_me.setlist_music.exception.ResourceNotFoundException;
import com.danielvitor_me.setlist_music.model.dto.artist.ArtistSummaryDTO;
import com.danielvitor_me.setlist_music.model.dto.setlist.SetlistRequestDTO;
import com.danielvitor_me.setlist_music.model.dto.setlist.SetlistResponseDTO;
import com.danielvitor_me.setlist_music.model.dto.song.SongSummaryDTO;
import com.danielvitor_me.setlist_music.model.entity.Setlist;
import com.danielvitor_me.setlist_music.model.entity.Song;
import com.danielvitor_me.setlist_music.repository.SetlistRepository;
import com.danielvitor_me.setlist_music.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SetlistService {

    private final SetlistRepository setlistRepository;
    private final SongRepository songRepository;

    @Transactional(readOnly = true)
    public SetlistResponseDTO findById(Long id) {
        Setlist setlist = setlistRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Setlist com o id " + id + " não encontrada")
        );

        return toResponseDTO(setlist);
    }

    @Transactional(readOnly = true)
    public List<SetlistResponseDTO> findAll() {
        return setlistRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SetlistResponseDTO> findByName(String name) {
        return setlistRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SetlistResponseDTO> findBySongTitle(String title) {
        return setlistRepository.findBySongs_TitleContainingIgnoreCase(title).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SetlistResponseDTO> findBySongArtistName(String name) {
        return setlistRepository.findBySongs_Artists_NameContainingIgnoreCase(name).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SetlistResponseDTO> findByDateBetween(LocalDateTime start, LocalDateTime end) {
        return setlistRepository.findByEventDateBetween(start, end).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public SetlistResponseDTO create(SetlistRequestDTO dto) {
        Setlist setlist = Setlist.builder()
                .name(dto.name())
                .eventDate(dto.eventDate())
                .build();

        return toResponseDTO(setlistRepository.save(setlist));
    }

    @Transactional
    public SetlistResponseDTO update(Long id, SetlistRequestDTO dto) {
        Setlist setlist = setlistRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Setlist com o id " + id + " não encontrada")
        );

        setlist.setName(dto.name());
        setlist.setEventDate(dto.eventDate());

        return toResponseDTO(setlistRepository.save(setlist));
    }

    @Transactional
    public void delete(Long id) {
        if (!setlistRepository.existsById(id)) {
            throw new ResourceNotFoundException("Setlist com o id " + id + " não encontrada");
        }
        setlistRepository.deleteById(id);
    }

    @Transactional
    public SetlistResponseDTO addSong(Long setlistId, Long songId) {
        Setlist setlist = setlistRepository.findById(setlistId).orElseThrow(
                () -> new ResourceNotFoundException("Setlist com o id " + setlistId + " não encontrada")
        );

        Song song = songRepository.findById(songId).orElseThrow(
                () -> new ResourceNotFoundException("Música com o id" + songId + " não encontrada")
        );

        boolean alreadyInSetlist = setlist.getSongs().stream()
                .anyMatch(s -> s.getId().equals(songId));

        if (alreadyInSetlist) {
            throw new BusinessException("Música já está na playlist");
        }

        setlist.getSongs().add(song);
        return toResponseDTO(setlistRepository.save(setlist));
    }

    @Transactional
    public SetlistResponseDTO removeSong(Long setlistId, Long songId) {
        Setlist setlist = setlistRepository.findById(setlistId).orElseThrow(
                () -> new ResourceNotFoundException("Setlist com o id " + setlistId + " não encontrada")
        );

        boolean removed = setlist.getSongs().removeIf(s -> s.getId().equals(songId));

        if (!removed) {
            throw new ResourceNotFoundException("Música com o id " + songId + " não encontrada na setlist");
        }

        return toResponseDTO(setlistRepository.save(setlist));
    }

    @Transactional
    public SetlistResponseDTO reorder(Long setlistId, List<Long> orderedIds) {
        Setlist setlist = setlistRepository.findById(setlistId).orElseThrow(
                () -> new ResourceNotFoundException("Setlist com o id " + setlistId + " não encontrada")
        );

        List<Long> currentIds = setlist.getSongs().stream()
                .map(Song::getId)
                .toList();

        boolean sameElements = orderedIds.size() == currentIds.size()
                               && new HashSet<>(currentIds).containsAll(orderedIds);
        if (!sameElements) {
            throw new BusinessException("A lista de ids deve conter exatamente as músicas atuais da setlist");
        }

        Map<Long, Song> songMap = setlist.getSongs().stream()
                .collect(Collectors.toMap(Song::getId, s -> s));

        List<Song> reordered = orderedIds.stream()
                .map(songMap::get)
                .toList();

        setlist.getSongs().clear();
        setlist.getSongs().addAll(reordered);

        return toResponseDTO(setlistRepository.save(setlist));
    }

    private SetlistResponseDTO toResponseDTO(Setlist setlist) {
        return new SetlistResponseDTO(
                setlist.getId(),
                setlist.getName(),
                setlist.getEventDate(),
                setlist.getSongs().stream().map(
                        s -> new SongSummaryDTO(s.getId(), s.getTitle(), s.getArtists().stream().map(
                                a -> new ArtistSummaryDTO(a.getId(), a.getName())
                        ).collect(Collectors.toSet()), s.getAlbum())
                ).toList()
        );
    }
}