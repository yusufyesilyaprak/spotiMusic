package com.example.spotiMusic.mapper;

import com.example.spotiMusic.dto.request.SongCreateRequest;
import com.example.spotiMusic.dto.response.SongResponse;
import com.example.spotiMusic.entity.ArtistEntity;
import com.example.spotiMusic.entity.CategoryEntity;
import com.example.spotiMusic.entity.SongEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SongMapperTest {

    @Test
    void shouldMapSongCreateRequestToEntityWhenActiveIsProvided() {
        // Arrange
        SongCreateRequest request = new SongCreateRequest();
        request.setName("Blinding Lights");
        request.setDuration(200);
        request.setReleaseDate(LocalDate.of(2019, 11, 29));
        request.setActive(false);

        ArtistEntity artist = ArtistEntity.builder().id(1L).name("The Weeknd").build();
        CategoryEntity category = CategoryEntity.builder().id(1L).name("Pop").build();

        // Act
        SongEntity entity = SongMapper.toEntity(request, artist, category);

        // Assert
        assertNotNull(entity);
        assertEquals("Blinding Lights", entity.getName());
        assertEquals(200, entity.getDuration());
        assertEquals(LocalDate.of(2019, 11, 29), entity.getReleaseDate());
        assertFalse(entity.getActive());
        assertEquals(artist, entity.getArtist());
        assertEquals(category, entity.getCategory());
        assertNotNull(entity.getCreatedDate());
    }

    @Test
    void shouldMapSongCreateRequestToEntityWhenActiveIsNullAndDefaultToTrue() {
        // Arrange
        SongCreateRequest request = new SongCreateRequest();
        request.setName("Starboy");
        request.setActive(null); // Explicitly null to cover ternary branch

        ArtistEntity artist = ArtistEntity.builder().id(1L).build();
        CategoryEntity category = CategoryEntity.builder().id(1L).build();

        // Act
        SongEntity entity = SongMapper.toEntity(request, artist, category);

        // Assert
        assertNotNull(entity);
        assertTrue(entity.getActive()); // Should default to true
    }

    @Test
    void shouldReturnNullWhenSongCreateRequestIsNull() {
        // Act
        SongEntity entity = SongMapper.toEntity(null, new ArtistEntity(), new CategoryEntity());

        // Assert
        assertNull(entity);
    }

    @Test
    void shouldMapSongEntityToResponseWithArtistAndCategory() {
        // Arrange
        ArtistEntity artist = ArtistEntity.builder().id(1L).name("The Weeknd").build();
        CategoryEntity category = CategoryEntity.builder().id(1L).name("Pop").build();

        SongEntity entity = SongEntity.builder()
                .id(1L)
                .name("Blinding Lights")
                .duration(200)
                .releaseDate(LocalDate.of(2019, 11, 29))
                .active(true)
                .artist(artist)
                .category(category)
                .build();

        // Act
        SongResponse response = SongMapper.toResponse(entity);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Blinding Lights", response.getName());
        assertTrue(response.getActive());
        assertNotNull(response.getArtist());
        assertEquals(1L, response.getArtist().getId());
        assertEquals("The Weeknd", response.getArtist().getName());
        assertNotNull(response.getCategory());
        assertEquals(1L, response.getCategory().getId());
        assertEquals("Pop", response.getCategory().getName());
    }

    @Test
    void shouldMapSongEntityToResponseWithNullArtistAndCategory() {
        // Arrange
        SongEntity entity = SongEntity.builder()
                .id(1L)
                .name("Unknown Song")
                .artist(null) // Explicitly null to cover ternary branch
                .category(null)
                .build();

        // Act
        SongResponse response = SongMapper.toResponse(entity);

        // Assert
        assertNotNull(response);
        assertEquals("Unknown Song", response.getName());
        assertNull(response.getArtist());
        assertNull(response.getCategory());
    }

    @Test
    void shouldReturnNullWhenSongEntityIsNull() {
        // Act
        SongResponse response = SongMapper.toResponse(null);

        // Assert
        assertNull(response);
    }

    @Test
    void shouldCoverDefaultConstructor() {
        SongMapper mapper = new SongMapper();
        assertNotNull(mapper);
    }
}