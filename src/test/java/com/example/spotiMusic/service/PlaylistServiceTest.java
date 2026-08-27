package com.example.spotiMusic.service;

import com.example.spotiMusic.entity.PlaylistEntity;
import com.example.spotiMusic.entity.SongEntity;
import com.example.spotiMusic.entity.UserEntity;
import com.example.spotiMusic.repository.PlaylistRepository;
import com.example.spotiMusic.repository.SongRepository;
import com.example.spotiMusic.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PlaylistServiceTest {

    @Mock
    private PlaylistRepository playlistRepository;

    @Mock
    private SongRepository songRepository;

    // Servisin kullanıcı ID'sini bulabilmesi için UserRepository mock olarak eklendi
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PlaylistService playlistService;

    // 1. Can a user add a song to their own playlist?
    @Test
    public void shouldAddSongToPlaylistSuccessfully() {
        // Arrange
        Long playlistId = 1L;
        Long songId = 1L;
        String username = "testuser@gmail.com";

        UserEntity owner = UserEntity.builder().email(username).build();
        PlaylistEntity playlist = PlaylistEntity.builder()
                .id(playlistId)
                .user(owner)
                .songs(new ArrayList<>())
                .build();
        SongEntity song = SongEntity.builder().id(songId).build();

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(songId)).thenReturn(Optional.of(song));

        // Act
        playlistService.addSongToPlaylist(playlistId, songId, username);

        // Assert
        assertTrue(playlist.getSongs().contains(song));
        verify(playlistRepository, times(1)).save(playlist);
    }

    // 2. Is it prevented if a user tries to add a song to another user's playlist?
    @Test
    public void shouldThrowExceptionWhenAddingSongToAnotherUsersPlaylist() {
        // Arrange
        Long playlistId = 1L;
        Long songId = 1L;
        String requestUsername = "attacker@gmail.com";
        String ownerUsername = "owner@gmail.com";

        UserEntity owner = UserEntity.builder().email(ownerUsername).build();
        PlaylistEntity playlist = PlaylistEntity.builder()
                .id(playlistId)
                .user(owner)
                .songs(new ArrayList<>())
                .build();

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            playlistService.addSongToPlaylist(playlistId, songId, requestUsername);
        });

        // Verify that it never attempted to save the modified playlist
        verify(playlistRepository, never()).save(any(PlaylistEntity.class));
    }

    // 3. Is it prevented if the same song is added twice?
    @Test
    public void shouldThrowExceptionWhenSongAlreadyInPlaylist() {
        // Arrange
        Long playlistId = 1L;
        Long songId = 1L;
        String username = "testuser@gmail.com";

        UserEntity owner = UserEntity.builder().email(username).build();
        SongEntity song = SongEntity.builder().id(songId).build();

        // Add the song to the list beforehand
        List<SongEntity> existingSongs = new ArrayList<>();
        existingSongs.add(song);

        PlaylistEntity playlist = PlaylistEntity.builder()
                .id(playlistId)
                .user(owner)
                .songs(existingSongs)
                .build();

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(songId)).thenReturn(Optional.of(song));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            playlistService.addSongToPlaylist(playlistId, songId, username);
        });

        verify(playlistRepository, never()).save(any(PlaylistEntity.class));
    }

    // 4. Çalma listesi sorunsuz bir şekilde siliniyor mu?
    @Test
    void shouldDeletePlaylistSuccessfully() {
        // Arrange
        Long playlistId = 1L;
        doNothing().when(playlistRepository).removeAllSongsFromPlaylist(playlistId);
        doNothing().when(playlistRepository).deleteById(playlistId);

        // Act
        playlistService.deletePlaylist(playlistId);

        // Assert
        verify(playlistRepository, times(1)).removeAllSongsFromPlaylist(playlistId);
        verify(playlistRepository, times(1)).deleteById(playlistId);
    }

    // 5. Kullanıcının kendi çalma listeleri getiriliyor mu?
    @Test
    void shouldGetUserPlaylistsSuccessfully() {
        // Arrange
        String username = "testuser@gmail.com";
        Long userId = 1L;

        // Kullanıcıyı ve çalma listesini oluşturuyoruz
        UserEntity user = UserEntity.builder().id(userId).email(username).build();
        PlaylistEntity playlist = PlaylistEntity.builder().id(1L).name("My Hits").build();

        // Servisin içeride önce kullanıcıyı bulup, sonra ID'siyle çalma listesini çektiğini varsayıyoruz
        when(userRepository.findByEmail(username)).thenReturn(Optional.of(user));
        when(playlistRepository.findByUserId(userId)).thenReturn(List.of(playlist));

        // Act
        var responseList = playlistService.getUserPlaylists(username);

        // Assert
        assertNotNull(responseList);
        assertFalse(responseList.isEmpty());

        // İki metodun da başarıyla çağrıldığını doğruluyoruz
        verify(userRepository, times(1)).findByEmail(username);
        verify(playlistRepository, times(1)).findByUserId(userId);
    }

    // ==========================================
    // CREATE PLAYLIST TESTS
    // ==========================================

    @Test
    void shouldCreatePlaylistSuccessfully() {
        // Arrange
        String userEmail = "testuser@gmail.com";
        com.example.spotiMusic.dto.request.PlaylistCreateRequest request = new com.example.spotiMusic.dto.request.PlaylistCreateRequest();
        request.setName("Workout Hits");
        request.setDescription("Energy boost");

        UserEntity user = UserEntity.builder().id(1L).email(userEmail).build();
        PlaylistEntity savedPlaylist = PlaylistEntity.builder()
                .id(1L)
                .name(request.getName())
                .description(request.getDescription())
                .user(user)
                .songs(new ArrayList<>())
                .build();

        // Assuming your service uses userRepository to fetch the user by email
        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(playlistRepository.save(any(PlaylistEntity.class))).thenReturn(savedPlaylist);

        // Act
        // Note: Make sure the return type matches your mapping logic
        var response = playlistService.createPlaylist(request, userEmail);

        // Assert
        assertNotNull(response);
        assertEquals("Workout Hits", response.getName());
        verify(userRepository, times(1)).findByEmail(userEmail);
        verify(playlistRepository, times(1)).save(any(PlaylistEntity.class));
    }

    // ==========================================
    // GET PLAYLIST SONGS TESTS
    // ==========================================

    @Test
    void shouldGetPlaylistSongsSuccessfully() {
        // Arrange
        Long playlistId = 1L;
        String userEmail = "testuser@gmail.com";

        UserEntity owner = UserEntity.builder().email(userEmail).build();
        SongEntity song1 = SongEntity.builder().id(1L).name("Song 1").duration(200).build();
        SongEntity song2 = SongEntity.builder().id(2L).name("Song 2").duration(250).build();

        List<SongEntity> songs = new ArrayList<>();
        songs.add(song1);
        songs.add(song2);

        PlaylistEntity playlist = PlaylistEntity.builder()
                .id(playlistId)
                .user(owner)
                .songs(songs)
                .build();

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));

        // Act
        var responses = playlistService.getPlaylistSongs(playlistId, userEmail);

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals("Song 1", responses.get(0).getName());
        verify(playlistRepository, times(1)).findById(playlistId);
    }

    // ==========================================
    // REMOVE SONG FROM PLAYLIST TESTS
    // ==========================================

    @Test
    void shouldRemoveSongFromPlaylistSuccessfully() {
        // Arrange
        Long playlistId = 1L;
        Long songId = 1L;
        String userEmail = "testuser@gmail.com";

        UserEntity owner = UserEntity.builder().email(userEmail).build();
        SongEntity song = SongEntity.builder().id(songId).name("Target Song").build();

        List<SongEntity> songs = new ArrayList<>();
        songs.add(song); // The song is in the playlist

        PlaylistEntity playlist = PlaylistEntity.builder()
                .id(playlistId)
                .user(owner)
                .songs(songs)
                .build();

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(songId)).thenReturn(Optional.of(song));

        // Act
        playlistService.removeSongFromPlaylist(playlistId, songId, userEmail);

        // Assert
        assertFalse(playlist.getSongs().contains(song));
        verify(playlistRepository, times(1)).save(playlist);
    }

    @Test
    void shouldThrowExceptionWhenRemovingNonExistentSong() {
        // Arrange
        Long playlistId = 1L;
        Long songId = 99L;
        String userEmail = "testuser@gmail.com";

        UserEntity owner = UserEntity.builder().email(userEmail).build();
        PlaylistEntity playlist = PlaylistEntity.builder()
                .id(playlistId)
                .user(owner)
                .songs(new ArrayList<>())
                .build();

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(songId)).thenReturn(Optional.empty()); // Song not in DB

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            playlistService.removeSongFromPlaylist(playlistId, songId, userEmail);
        });

        verify(playlistRepository, never()).save(any(PlaylistEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenRemovingSongNotInPlaylist() {
        // Arrange
        Long playlistId = 1L;
        Long songId = 1L;
        String userEmail = "testuser@gmail.com";

        UserEntity owner = UserEntity.builder().email(userEmail).build();
        SongEntity song = SongEntity.builder().id(songId).build();

        // Playlist is empty, so it does not contain the song
        PlaylistEntity playlist = PlaylistEntity.builder()
                .id(playlistId)
                .user(owner)
                .songs(new ArrayList<>())
                .build();

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(songId)).thenReturn(Optional.of(song));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            playlistService.removeSongFromPlaylist(playlistId, songId, userEmail);
        });

        verify(playlistRepository, never()).save(any(PlaylistEntity.class));
    }

    // ==========================================
    // NULL BRANCH
    // ==========================================

    @Test
    void shouldHandleNullSongsListWhenMappingToResponse() {
        // Arrange
        String username = "testuser@gmail.com";
        Long userId = 1L;

        UserEntity user = UserEntity.builder().id(userId).email(username).build();

        // Explicitly passing 'null' for songs to cover the false branch of the ternary operator
        PlaylistEntity playlist = PlaylistEntity.builder()
                .id(1L)
                .name("Null Songs Playlist")
                .songs(null)
                .build();

        when(userRepository.findByEmail(username)).thenReturn(Optional.of(user));
        when(playlistRepository.findByUserId(userId)).thenReturn(List.of(playlist));

        // Act
        var responseList = playlistService.getUserPlaylists(username);

        // Assert
        assertNotNull(responseList);
        assertEquals(1, responseList.size());

    }
}