package com.danielvitor_me.setlist_music.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Setlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private LocalDateTime eventDate;

    @ManyToMany
    @JoinTable(
            name = "setlists_songs",
            joinColumns = @JoinColumn(name = "setlist_id"),
            inverseJoinColumns = @JoinColumn(name = "song_id")
    )
    @OrderColumn(name = "song_order")
    @Builder.Default
    private List<Song> songs = new ArrayList<>();

}