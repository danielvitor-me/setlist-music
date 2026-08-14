CREATE TABLE song
(
    id               BIGINT PRIMARY KEY,
    title            TEXT NOT NULL,
    album            TEXT,
    duration_seconds INT,
    bpm              INT
);

CREATE TABLE artist
(
    id   BIGINT PRIMARY KEY,
    name TEXT NOT NULL
);

CREATE TABLE setlist
(
    id         BIGINT PRIMARY KEY,
    name       TEXT NOT NULL,
    event_date TIMESTAMP
);

CREATE TABLE songs_artists
(
    song_id   BIGINT NOT NULL,
    artist_id BIGINT NOT NULL,
    PRIMARY KEY (song_id, artist_id),
    CONSTRAINT fk_sa_song FOREIGN KEY (song_id) REFERENCES song (id),
    CONSTRAINT fk_sa_artist FOREIGN KEY (artist_id) REFERENCES artist (id)
);

CREATE TABLE setlists_songs
(
    setlist_id BIGINT NOT NULL,
    song_id    BIGINT NOT NULL,
    song_order INT    NOT NULL,
    PRIMARY KEY (setlist_id, song_order),
    CONSTRAINT fk_ss_song FOREIGN KEY (song_id) REFERENCES song (id),
    CONSTRAINT fk_ss_setlist FOREIGN KEY (setlist_id) REFERENCES setlist (id)
);