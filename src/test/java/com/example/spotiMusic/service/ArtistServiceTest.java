package com.example.spotiMusic.service;

import com.example.spotiMusic.dto.request.ArtistCreateRequest;
import com.example.spotiMusic.dto.request.ArtistUpdateRequest;
import com.example.spotiMusic.dto.response.ArtistResponse;
import com.example.spotiMusic.entity.ArtistEntity;
import com.example.spotiMusic.exception.ArtistAlreadyExistsException;
import com.example.spotiMusic.exception.ArtistNotFoundException;
import com.example.spotiMusic.repository.ArtistRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArtistServiceTest {

    @Mock
    private ArtistRepository artistRepository;

    @InjectMocks
    private ArtistService artistService;

    // ==========================================
    // CREATE ARTIST TESTS
    // ==========================================

    @Test
    void shouldCreateArtistSuccessfully() {
        // Arrange
        ArtistCreateRequest request = new ArtistCreateRequest();
        request.setName("The Weeknd");

        ArtistEntity savedEntity = ArtistEntity.builder()
                .id(1L)
                .name("The Weeknd")
                .build();

        when(artistRepository.existsByName(request.getName())).thenReturn(false);
        when(artistRepository.save(any(ArtistEntity.class))).thenReturn(savedEntity);

        // Act
        ArtistResponse response = artistService.createArtist(request);

        // Assert
        assertNotNull(response);
        assertEquals("The Weeknd", response.getName());
        verify(artistRepository, times(1)).existsByName(request.getName());
        verify(artistRepository, times(1)).save(any(ArtistEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingExistingArtist() {
        // Arrange
        ArtistCreateRequest request = new ArtistCreateRequest();
        request.setName("The Weeknd");

        when(artistRepository.existsByName(request.getName())).thenReturn(true);

        // Act & Assert
        assertThrows(ArtistAlreadyExistsException.class, () -> {
            artistService.createArtist(request);
        });

        verify(artistRepository, never()).save(any(ArtistEntity.class));
    }

    // ==========================================
    // GET ARTIST BY ID TESTS
    // ==========================================

    @Test
    void shouldGetArtistByIdSuccessfully() {
        // Arrange
        Long artistId = 1L;
        ArtistEntity entity = ArtistEntity.builder().id(artistId).name("Drake").build();

        when(artistRepository.findById(artistId)).thenReturn(Optional.of(entity));

        // Act
        ArtistResponse response = artistService.getArtistById(artistId);

        // Assert
        assertNotNull(response);
        assertEquals("Drake", response.getName());
        verify(artistRepository, times(1)).findById(artistId);
    }

    @Test
    void shouldThrowExceptionWhenGetArtistByIdNotFound() {
        // Arrange
        Long artistId = 99L;
        when(artistRepository.findById(artistId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ArtistNotFoundException.class, () -> {
            artistService.getArtistById(artistId);
        });
    }

    // ==========================================
    // GET ALL ARTISTS TESTS
    // ==========================================

    @Test
    void shouldGetAllArtistsSuccessfully() {
        // Arrange
        ArtistEntity artist1 = ArtistEntity.builder().id(1L).name("Artist One").build();
        ArtistEntity artist2 = ArtistEntity.builder().id(2L).name("Artist Two").build();

        when(artistRepository.findAll()).thenReturn(Arrays.asList(artist1, artist2));

        // Act
        List<ArtistResponse> responses = artistService.getAllArtists();

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        verify(artistRepository, times(1)).findAll();
    }

    // ==========================================
    // UPDATE ARTIST TESTS
    // ==========================================

    @Test
    void shouldUpdateArtistSuccessfullyWhenNameRemainsTheSame() {
        // Arrange
        Long artistId = 1L;
        ArtistUpdateRequest request = new ArtistUpdateRequest();
        request.setName("Same Name");
        request.setBiography("Updated bio");

        ArtistEntity existingEntity = ArtistEntity.builder()
                .id(artistId)
                .name("Same Name")
                .biography("Old bio")
                .build();

        when(artistRepository.findById(artistId)).thenReturn(Optional.of(existingEntity));
        when(artistRepository.save(any(ArtistEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ArtistResponse response = artistService.updateArtist(artistId, request);

        // Assert
        assertNotNull(response);
        assertEquals("Same Name", response.getName());
        assertEquals("Updated bio", response.getBiography());
        // existsByName should NOT be called because the name didn't change
        verify(artistRepository, never()).existsByName(anyString());
        verify(artistRepository, times(1)).save(any(ArtistEntity.class));
    }

    @Test
    void shouldUpdateArtistSuccessfullyWhenNameChangesAndIsNotTaken() {
        // Arrange
        Long artistId = 1L;
        ArtistUpdateRequest request = new ArtistUpdateRequest();
        request.setName("New Name");
        request.setBiography("Updated bio");

        ArtistEntity existingEntity = ArtistEntity.builder()
                .id(artistId)
                .name("Old Name")
                .biography("Old bio")
                .build();

        when(artistRepository.findById(artistId)).thenReturn(Optional.of(existingEntity));
        when(artistRepository.existsByName(request.getName())).thenReturn(false);
        when(artistRepository.save(any(ArtistEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ArtistResponse response = artistService.updateArtist(artistId, request);

        // Assert
        assertNotNull(response);
        assertEquals("New Name", response.getName());
        verify(artistRepository, times(1)).existsByName(request.getName());
        verify(artistRepository, times(1)).save(any(ArtistEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentArtist() {
        // Arrange
        Long artistId = 99L;
        ArtistUpdateRequest request = new ArtistUpdateRequest();
        request.setName("New Name");

        when(artistRepository.findById(artistId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ArtistNotFoundException.class, () -> {
            artistService.updateArtist(artistId, request);
        });

        verify(artistRepository, never()).save(any(ArtistEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingArtistWithExistingName() {
        // Arrange
        Long artistId = 1L;
        ArtistUpdateRequest request = new ArtistUpdateRequest();
        request.setName("Taken Name");

        ArtistEntity existingEntity = ArtistEntity.builder()
                .id(artistId)
                .name("Old Name")
                .build();

        when(artistRepository.findById(artistId)).thenReturn(Optional.of(existingEntity));
        when(artistRepository.existsByName(request.getName())).thenReturn(true);

        // Act & Assert
        assertThrows(ArtistAlreadyExistsException.class, () -> {
            artistService.updateArtist(artistId, request);
        });

        verify(artistRepository, never()).save(any(ArtistEntity.class));
    }

    // ==========================================
    // DELETE ARTIST TESTS
    // ==========================================

    @Test
    void shouldDeleteArtistSuccessfully() {
        // Arrange
        Long artistId = 1L;
        when(artistRepository.existsById(artistId)).thenReturn(true);
        doNothing().when(artistRepository).deleteById(artistId);

        // Act
        artistService.deleteArtist(artistId);

        // Assert
        verify(artistRepository, times(1)).existsById(artistId);
        verify(artistRepository, times(1)).deleteById(artistId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentArtist() {
        // Arrange
        Long artistId = 99L;
        when(artistRepository.existsById(artistId)).thenReturn(false);

        // Act & Assert
        assertThrows(ArtistNotFoundException.class, () -> {
            artistService.deleteArtist(artistId);
        });

        verify(artistRepository, never()).deleteById(anyLong());
    }

    // ==========================================
    // SEARCH ARTISTS TESTS
    // ==========================================

    @Test
    void shouldSearchArtistsByNameSuccessfully() {
        // Arrange
        ArtistEntity artist1 = ArtistEntity.builder().id(1L).name("The Weeknd").build();
        ArtistEntity artist2 = ArtistEntity.builder().id(2L).name("Weekend Warriors").build();
        ArtistEntity artist3 = ArtistEntity.builder().id(3L).name("Drake").build();

        // The repository returns all of them, and the service filters them
        when(artistRepository.findAll()).thenReturn(Arrays.asList(artist1, artist2, artist3));

        // Act
        List<ArtistResponse> responses = artistService.searchArtistsByName("week");

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size()); // Should match "The Weeknd" and "Weekend Warriors"
        verify(artistRepository, times(1)).findAll();
    }
}