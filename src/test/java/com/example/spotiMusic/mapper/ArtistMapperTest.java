package com.example.spotiMusic.mapper;

import com.example.spotiMusic.dto.request.ArtistCreateRequest;
import com.example.spotiMusic.dto.response.ArtistResponse;
import com.example.spotiMusic.entity.ArtistEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ArtistMapperTest {

    @Test
    void shouldMapArtistCreateRequestToEntity() {
        // Arrange
        ArtistCreateRequest request = new ArtistCreateRequest();
        request.setName("The Weeknd");
        request.setCountry("Canada");
        request.setBiography("Canadian singer");
        request.setBirthDate(LocalDate.of(1990, 2, 16));

        // Act
        ArtistEntity entity = ArtistMapper.toEntity(request);

        // Assert
        assertNotNull(entity);
        assertEquals("The Weeknd", entity.getName());
        assertEquals("Canada", entity.getCountry());
        assertEquals("Canadian singer", entity.getBiography());
        assertEquals(LocalDate.of(1990, 2, 16), entity.getBirthDate());
        assertNotNull(entity.getCreatedDate());
    }

    @Test
    void shouldReturnNullWhenArtistCreateRequestIsNull() {
        // Act
        ArtistEntity entity = ArtistMapper.toEntity(null);

        // Assert
        assertNull(entity);
    }

    @Test
    void shouldMapArtistEntityToResponse() {
        // Arrange
        ArtistEntity entity = ArtistEntity.builder()
                .id(1L)
                .name("Drake")
                .country("Canada")
                .biography("Canadian rapper")
                .birthDate(LocalDate.of(1986, 10, 24))
                .createdDate(LocalDateTime.now())
                .build();

        // Act
        ArtistResponse response = ArtistMapper.toResponse(entity);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Drake", response.getName());
        assertEquals("Canada", response.getCountry());
        assertEquals("Canadian rapper", response.getBiography());
        assertEquals(entity.getBirthDate(), response.getBirthDate());
        assertEquals(entity.getCreatedDate(), response.getCreatedDate());
    }

    @Test
    void shouldReturnNullWhenArtistEntityIsNull() {
        // Act
        ArtistResponse response = ArtistMapper.toResponse(null);

        // Assert
        assertNull(response);
    }

    @Test
    void shouldCoverDefaultConstructor() {
        ArtistMapper mapper = new ArtistMapper();
        assertNotNull(mapper);
    }
}