package com.example.spotiMusic.repository;

import com.example.spotiMusic.entity.PlaylistEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlaylistRepository extends JpaRepository<PlaylistEntity, Long> {

    List<PlaylistEntity> findByUserId(Long userId);

    @Query("SELECT p FROM PlaylistEntity p JOIN p.songs s WHERE s.id = :songId")
    List<PlaylistEntity> findPlaylistsBySongId(@Param("songId") Long songId);

    @Modifying
    @Query(value = "DELETE FROM playlist_songs WHERE playlist_id = :playlistId", nativeQuery = true)
    void removeAllSongsFromPlaylist(@Param("playlistId") Long playlistId);
}