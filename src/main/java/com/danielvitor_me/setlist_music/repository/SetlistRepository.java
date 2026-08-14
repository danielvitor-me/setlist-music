package com.danielvitor_me.setlist_music.repository;

import com.danielvitor_me.setlist_music.model.entity.Setlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SetlistRepository extends JpaRepository<Setlist, Long> {

    List<Setlist> findByNameContainingIgnoreCase(String name);

    List<Setlist> findBySongs_TitleContainingIgnoreCase(String titleSong);

    List<Setlist> findBySongs_Artists_NameContainingIgnoreCase(String artistName);

    List<Setlist> findByEventDateBetween(LocalDateTime start, LocalDateTime end);
}
