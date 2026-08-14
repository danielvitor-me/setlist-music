package com.danielvitor_me.setlist_music.repository;

import com.danielvitor_me.setlist_music.model.entity.Artist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArtistRepository extends JpaRepository<Artist, Long> {

    List<Artist> findByNameContainingIgnoreCase(String name);

    List<Artist> findBySongs_TitleContainingIgnoreCase(String songTitle);

}
