package com.danielvitor_me.setlist_music.repository;

import com.danielvitor_me.setlist_music.model.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findByTitleContainingIgnoreCase(String title);

    List<Song> findByArtists_NameContainingIgnoreCase(String artistName);

    List<Song> findByAlbumContainingIgnoreCase(String album);

    @Query("SELECT s FROM Song s JOIN s.artists a WHERE a.id = :artistId")
    List<Song> findSongsByArtistId(@Param("artistId") Long artistId);

}