package com.example.spotiMusic.service;

import com.example.spotiMusic.dto.request.SongCreateRequest;
import com.example.spotiMusic.dto.request.SongUpdateRequest;
import com.example.spotiMusic.dto.response.SongResponse;
import com.example.spotiMusic.entity.ArtistEntity;
import com.example.spotiMusic.entity.CategoryEntity;
import com.example.spotiMusic.entity.SongEntity;
import com.example.spotiMusic.exception.SongNotFoundException;
import com.example.spotiMusic.repository.ArtistRepository;
import com.example.spotiMusic.repository.CategoryRepository;
import com.example.spotiMusic.repository.SongRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SongServiceTest {

    @Mock
    private SongRepository songRepository;

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private SongService songService;

    // 1. Is song creation blocked if Artist is not found?
    @Test
    void shouldThrowExceptionWhenArtistNotFound() {
        // Arrange
        SongCreateRequest request = new SongCreateRequest();
        request.setName("Test Song");
        request.setArtistId(99L);
        request.setCategoryId(1L);

        when(artistRepository.findById(request.getArtistId())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            songService.createSong(request);
        });

        // Verify that the song was never saved to the database
        verify(songRepository, never()).save(any(SongEntity.class));
    }

    // 2. Is song creation blocked if Category is not found?
    @Test
    void shouldThrowExceptionWhenCategoryNotFound() {
        // Arrange
        SongCreateRequest request = new SongCreateRequest();
        request.setName("Test Song");
        request.setArtistId(1L);
        request.setCategoryId(99L);

        ArtistEntity mockArtist = ArtistEntity.builder().id(1L).name("Test Artist").build();

        // Artist exists, but category does not
        when(artistRepository.findById(request.getArtistId())).thenReturn(Optional.of(mockArtist));
        when(categoryRepository.findById(request.getCategoryId())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            songService.createSong(request);
        });

        verify(songRepository, never()).save(any(SongEntity.class));
    }

    // 3. Is the song created successfully?
    @Test
    void shouldCreateSongSuccessfully() {
        // Arrange
        SongCreateRequest request = new SongCreateRequest();
        request.setName("Blinding Lights");
        request.setDuration(200);
        request.setArtistId(1L);
        request.setCategoryId(1L);

        ArtistEntity mockArtist = ArtistEntity.builder().id(1L).name("The Weeknd").build();
        CategoryEntity mockCategory = CategoryEntity.builder().id(1L).name("Pop").build();

        SongEntity savedSong = SongEntity.builder()
                .id(1L)
                .name("Blinding Lights")
                .duration(200)
                .artist(mockArtist)
                .category(mockCategory)
                .build();

        when(artistRepository.findById(request.getArtistId())).thenReturn(Optional.of(mockArtist));
        when(categoryRepository.findById(request.getCategoryId())).thenReturn(Optional.of(mockCategory));
        when(songRepository.save(any(SongEntity.class))).thenReturn(savedSong);

        // Act
        SongResponse response = songService.createSong(request);

        // Assert
        assertNotNull(response);
        assertEquals("Blinding Lights", response.getName());
        assertEquals(200, response.getDuration());
        verify(songRepository, times(1)).save(any(SongEntity.class));
    }

    // 4. Get all songs successfully
    @Test
    void shouldGetAllSongsSuccessfully() {
        // Arrange
        ArtistEntity mockArtist = ArtistEntity.builder().id(1L).name("The Weeknd").build();
        CategoryEntity mockCategory = CategoryEntity.builder().id(1L).name("Pop").build();
        SongEntity song = SongEntity.builder().id(1L).name("Blinding Lights").artist(mockArtist).category(mockCategory).build();

        when(songRepository.findAll()).thenReturn(java.util.List.of(song));

        // Act
        var responseList = songService.getAllSongs();

        // Assert
        assertNotNull(responseList);
        assertFalse(responseList.isEmpty());
        verify(songRepository, times(1)).findAll();
    }

    // 5. Delete song successfully
    @Test
    void shouldDeleteSongSuccessfully() {
        // Arrange
        Long songId = 1L;
        doNothing().when(songRepository).removeSongFromAllPlaylists(songId);
        doNothing().when(songRepository).deleteById(songId);

        // Act
        songService.deleteSong(songId);

        // Assert
        verify(songRepository, times(1)).removeSongFromAllPlaylists(songId);
        verify(songRepository, times(1)).deleteById(songId);
    }

    // ==========================================
    // GET SONG BY ID TESTS
    // ==========================================

    @Test
    void shouldGetSongByIdSuccessfully() {
        // Arrange
        Long songId = 1L;
        SongEntity song = SongEntity.builder().id(songId).name("Test Song").build();
        when(songRepository.findById(songId)).thenReturn(Optional.of(song));

        // Act
        SongResponse response = songService.getSongById(songId);

        // Assert
        assertNotNull(response);
        assertEquals("Test Song", response.getName());
        verify(songRepository, times(1)).findById(songId);
    }

    @Test
    void shouldThrowExceptionWhenGetSongByIdNotFound() {
        // Arrange
        Long songId = 99L;
        when(songRepository.findById(songId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(SongNotFoundException.class, () -> {
            songService.getSongById(songId);
        });
    }

    // ==========================================
    // UPDATE SONG TESTS
    // ==========================================

    @Test
    void shouldUpdateSongSuccessfully() {
        // Arrange
        Long songId = 1L;
        SongUpdateRequest request = new SongUpdateRequest();
        request.setName("Updated Song");
        request.setDuration(300);
        request.setReleaseDate(java.time.LocalDate.of(2023, 1, 1));
        request.setActive(true);
        request.setArtistId(2L);
        request.setCategoryId(2L);

        SongEntity existingSong = SongEntity.builder().id(songId).name("Old Song").build();
        ArtistEntity newArtist = ArtistEntity.builder().id(2L).name("New Artist").build();
        CategoryEntity newCategory = CategoryEntity.builder().id(2L).name("New Category").build();

        when(songRepository.findById(songId)).thenReturn(Optional.of(existingSong));
        when(artistRepository.findById(request.getArtistId())).thenReturn(Optional.of(newArtist));
        when(categoryRepository.findById(request.getCategoryId())).thenReturn(Optional.of(newCategory));

        // Return the updated object when save is called
        when(songRepository.save(any(SongEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        SongResponse response = songService.updateSong(songId, request);

        // Assert
        assertNotNull(response);
        assertEquals("Updated Song", response.getName());
        assertEquals(300, response.getDuration());
        verify(songRepository, times(1)).save(any(SongEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentSong() {
        // Arrange
        Long songId = 99L;
        SongUpdateRequest request = new SongUpdateRequest();
        when(songRepository.findById(songId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            songService.updateSong(songId, request);
        });
        verify(songRepository, never()).save(any(SongEntity.class));
    }

    // ==========================================
    // FILTER AND SEARCH TESTS
    // ==========================================

    @Test
    void shouldSearchSongsByName() {
        // Arrange
        String keyword = "Blind";
        SongEntity song = SongEntity.builder().id(1L).name("Blinding Lights").build();
        when(songRepository.findByNameContainingIgnoreCase(keyword)).thenReturn(java.util.List.of(song));

        // Act
        var result = songService.searchSongsByName(keyword);

        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(songRepository, times(1)).findByNameContainingIgnoreCase(keyword);
    }

    @Test
    void shouldGetSongsByArtistId() {
        // Arrange
        Long artistId = 1L;
        SongEntity song = SongEntity.builder().id(1L).name("Artist Song").build();
        when(songRepository.findByArtistId(artistId)).thenReturn(java.util.List.of(song));

        // Act
        var result = songService.getSongsByArtistId(artistId);

        // Assert
        assertFalse(result.isEmpty());
        verify(songRepository, times(1)).findByArtistId(artistId);
    }

    @Test
    void shouldGetSongsByCategoryId() {
        // Arrange
        Long categoryId = 1L;
        SongEntity song = SongEntity.builder().id(1L).name("Category Song").build();
        when(songRepository.findByCategoryId(categoryId)).thenReturn(java.util.List.of(song));

        // Act
        var result = songService.getSongsByCategoryId(categoryId);

        // Assert
        assertFalse(result.isEmpty());
        verify(songRepository, times(1)).findByCategoryId(categoryId);
    }

    @Test
    void shouldGetSongsByActiveStatus() {
        // Arrange
        Boolean isActive = true;
        SongEntity song = SongEntity.builder().id(1L).name("Active Song").build();
        when(songRepository.findByActive(isActive)).thenReturn(java.util.List.of(song));

        // Act
        var result = songService.getSongsByActiveStatus(isActive);

        // Assert
        assertFalse(result.isEmpty());
        verify(songRepository, times(1)).findByActive(isActive);
    }

    @Test
    void shouldGetSongsReleasedAfter() {
        // Arrange
        java.time.LocalDate date = java.time.LocalDate.of(2020, 1, 1);
        SongEntity song = SongEntity.builder().id(1L).name("Recent Song").build();
        when(songRepository.findByReleaseDateAfter(date)).thenReturn(java.util.List.of(song));

        // Act
        var result = songService.getSongsReleasedAfter(date);

        // Assert
        assertFalse(result.isEmpty());
        verify(songRepository, times(1)).findByReleaseDateAfter(date);
    }

    @Test
    void shouldGetSongsByActiveStatusAndReleaseDate() {
        // Arrange
        Boolean isActive = true;
        java.time.LocalDate date = java.time.LocalDate.of(2020, 1, 1);
        SongEntity song = SongEntity.builder().id(1L).name("Target Song").build();
        when(songRepository.findByActiveAndReleaseDateAfter(isActive, date)).thenReturn(java.util.List.of(song));

        // Act
        var result = songService.getSongsByActiveStatusAndReleaseDate(isActive, date);

        // Assert
        assertFalse(result.isEmpty());
        verify(songRepository, times(1)).findByActiveAndReleaseDateAfter(isActive, date);
    }

    // ==========================================
    // EXPLICIT ACTIVE STATUS TESTS
    // ==========================================

    @Test
    void shouldCreateSongWithExplicitFalseActiveStatus() {
        // Arrange
        SongCreateRequest request = new SongCreateRequest();
        request.setName("Inactive Song");
        request.setDuration(200);
        request.setArtistId(1L);
        request.setCategoryId(1L);
        request.setActive(false);

        ArtistEntity mockArtist = ArtistEntity.builder().id(1L).name("Artist").build();
        CategoryEntity mockCategory = CategoryEntity.builder().id(1L).name("Category").build();

        when(artistRepository.findById(1L)).thenReturn(Optional.of(mockArtist));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(mockCategory));
        when(songRepository.save(any(SongEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        songService.createSong(request);

        // Assert
        verify(songRepository, times(1)).save(argThat(song -> song.getActive() == false));
    }

    @Test
    void shouldCreateSongWithExplicitTrueActiveStatus() {
        // Arrange
        SongCreateRequest request = new SongCreateRequest();
        request.setName("Active Song");
        request.setDuration(200);
        request.setArtistId(1L);
        request.setCategoryId(1L);
        request.setActive(true);

        ArtistEntity mockArtist = ArtistEntity.builder().id(1L).name("Artist").build();
        CategoryEntity mockCategory = CategoryEntity.builder().id(1L).name("Category").build();

        when(artistRepository.findById(1L)).thenReturn(Optional.of(mockArtist));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(mockCategory));
        when(songRepository.save(any(SongEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        songService.createSong(request);

        // Assert
        verify(songRepository, times(1)).save(argThat(song -> song.getActive() == true));
    }

    @Test
    void shouldUpdateSongWithExplicitFalseActiveStatus() {
        // Arrange
        Long songId = 1L;
        SongUpdateRequest request = new SongUpdateRequest();
        request.setName("Update Inactive Song");
        request.setDuration(250);
        request.setArtistId(1L);
        request.setCategoryId(1L);
        request.setActive(false);

        SongEntity existingSong = SongEntity.builder().id(songId).name("Old Song").active(true).build();
        ArtistEntity mockArtist = ArtistEntity.builder().id(1L).name("Artist").build();
        CategoryEntity mockCategory = CategoryEntity.builder().id(1L).name("Category").build();

        when(songRepository.findById(songId)).thenReturn(Optional.of(existingSong));
        when(artistRepository.findById(1L)).thenReturn(Optional.of(mockArtist));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(mockCategory));

        when(songRepository.save(any(SongEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        songService.updateSong(songId, request);

        // Assert
        verify(songRepository, times(1)).save(argThat(song -> song.getActive() == false));
    }

    @Test
    void shouldUpdateSongWithNullActiveStatus() {
        // Arrange
        Long songId = 1L;
        SongUpdateRequest request = new SongUpdateRequest();
        request.setName("Update Null Active Song");
        request.setDuration(250);
        request.setArtistId(1L);
        request.setCategoryId(1L);

        SongEntity existingSong = SongEntity.builder().id(songId).name("Old Song").active(false).build();
        ArtistEntity mockArtist = ArtistEntity.builder().id(1L).name("Artist").build();
        CategoryEntity mockCategory = CategoryEntity.builder().id(1L).name("Category").build();

        when(songRepository.findById(songId)).thenReturn(Optional.of(existingSong));
        when(artistRepository.findById(1L)).thenReturn(Optional.of(mockArtist));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(mockCategory));

        when(songRepository.save(any(SongEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        songService.updateSong(songId, request);

        // Assert
        // Verifies the branch where if active is null, it defaults to true
        verify(songRepository, times(1)).save(argThat(song -> song.getActive() == true));
    }

    @Test
    void shouldThrowExceptionWhenUpdateSongArtistNotFound() {
        // Arrange
        Long songId = 1L;
        SongUpdateRequest request = new SongUpdateRequest();
        request.setArtistId(99L);
        request.setCategoryId(1L);

        SongEntity existingSong = SongEntity.builder().id(songId).build();

        when(songRepository.findById(songId)).thenReturn(Optional.of(existingSong));
        when(artistRepository.findById(request.getArtistId())).thenReturn(Optional.empty()); // Triggers lambda$updateSong$4

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            songService.updateSong(songId, request);
        });
    }

    @Test
    void shouldThrowExceptionWhenUpdateSongCategoryNotFound() {
        // Arrange
        Long songId = 1L;
        SongUpdateRequest request = new SongUpdateRequest();
        request.setArtistId(1L);
        request.setCategoryId(99L);

        SongEntity existingSong = SongEntity.builder().id(songId).build();
        ArtistEntity artist = ArtistEntity.builder().id(1L).build();

        when(songRepository.findById(songId)).thenReturn(Optional.of(existingSong));
        when(artistRepository.findById(request.getArtistId())).thenReturn(Optional.of(artist));
        when(categoryRepository.findById(request.getCategoryId())).thenReturn(Optional.empty()); // Triggers lambda$updateSong$5

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            songService.updateSong(songId, request);
        });
    }
}