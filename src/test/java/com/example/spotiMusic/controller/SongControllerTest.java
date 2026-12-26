package com.example.spotiMusic.controller;

import com.example.spotiMusic.dto.request.SongCreateRequest;
import com.example.spotiMusic.dto.request.SongUpdateRequest;
import com.example.spotiMusic.dto.response.SongResponse;
import com.example.spotiMusic.service.iservice.ISongService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SongController.class)
@AutoConfigureMockMvc(addFilters = false)
class SongControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ISongService songService;

    @MockBean
    private com.example.spotiMusic.security.JwtService jwtService;

    @MockBean
    private com.example.spotiMusic.security.JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void shouldCreateSongSuccessfully() throws Exception {
        // Arrange
        SongCreateRequest request = new SongCreateRequest();
        request.setName("Blinding Lights");
        request.setDuration(200);
        request.setArtistId(1L);
        request.setCategoryId(1L);

        SongResponse response = SongResponse.builder().id(1L).name("Blinding Lights").duration(200).build();
        when(songService.createSong(any(SongCreateRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/songs/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Blinding Lights"));
    }

    @Test
    void shouldSearchSongsByName() throws Exception {
        // Arrange
        SongResponse response = SongResponse.builder().id(1L).name("Test Song").build();
        when(songService.searchSongsByName("Test")).thenReturn(Arrays.asList(response));

        // Act & Assert
        mockMvc.perform(get("/api/songs/search").param("name", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void shouldGetSongsByArtistId() throws Exception {
        // Arrange
        SongResponse response = SongResponse.builder().id(1L).name("Test Song").build();
        when(songService.getSongsByArtistId(1L)).thenReturn(Arrays.asList(response));

        // Act & Assert
        mockMvc.perform(get("/api/songs/getByArtist/{artistId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void shouldGetSongsByCategoryId() throws Exception {
        // Arrange
        SongResponse response = SongResponse.builder().id(1L).name("Test Song").build();
        when(songService.getSongsByCategoryId(1L)).thenReturn(Arrays.asList(response));

        // Act & Assert
        mockMvc.perform(get("/api/songs/getByCategory/{categoryId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    // ---  GET /getAll endpoint ---

    @Test
    void shouldGetAllSongsWithNoParams() throws Exception {
        // Arrange
        when(songService.getAllSongs()).thenReturn(Arrays.asList(SongResponse.builder().id(1L).build()));

        // Act & Assert
        mockMvc.perform(get("/api/songs/getAll"))
                .andExpect(status().isOk());
        verify(songService, times(1)).getAllSongs();
    }

    @Test
    void shouldGetSongsByActiveStatusOnly() throws Exception {
        // Arrange
        when(songService.getSongsByActiveStatus(true)).thenReturn(Arrays.asList(SongResponse.builder().id(1L).build()));

        // Act & Assert
        mockMvc.perform(get("/api/songs/getAll").param("active", "true"))
                .andExpect(status().isOk());
        verify(songService, times(1)).getSongsByActiveStatus(true);
    }

    @Test
    void shouldGetSongsByReleaseDateOnly() throws Exception {
        // Arrange
        LocalDate date = LocalDate.of(2023, 1, 1);
        when(songService.getSongsReleasedAfter(date)).thenReturn(Arrays.asList(SongResponse.builder().id(1L).build()));

        // Act & Assert
        mockMvc.perform(get("/api/songs/getAll").param("releaseDate", "2023-01-01"))
                .andExpect(status().isOk());
        verify(songService, times(1)).getSongsReleasedAfter(date);
    }

    @Test
    void shouldGetSongsByActiveStatusAndReleaseDate() throws Exception {
        // Arrange
        LocalDate date = LocalDate.of(2023, 1, 1);
        when(songService.getSongsByActiveStatusAndReleaseDate(true, date))
                .thenReturn(Arrays.asList(SongResponse.builder().id(1L).build()));

        // Act & Assert
        mockMvc.perform(get("/api/songs/getAll")
                        .param("active", "true")
                        .param("releaseDate", "2023-01-01"))
                .andExpect(status().isOk());
        verify(songService, times(1)).getSongsByActiveStatusAndReleaseDate(true, date);
    }

    @Test
    void shouldGetSongById() throws Exception {
        // Arrange
        SongResponse response = SongResponse.builder().id(1L).name("Test").build();
        when(songService.getSongById(1L)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/songs/getById/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void shouldUpdateSongSuccessfully() throws Exception {
        // Arrange
        SongUpdateRequest request = new SongUpdateRequest();
        request.setName("Updated");
        request.setArtistId(1L);
        request.setCategoryId(1L);

        SongResponse response = SongResponse.builder().id(1L).name("Updated").build();
        when(songService.updateSong(eq(1L), any(SongUpdateRequest.class))).thenReturn(response);
        // Act & Assert
        mockMvc.perform(put("/api/songs/update/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void shouldDeleteSongSuccessfully() throws Exception {
        // Arrange
        doNothing().when(songService).deleteSong(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/songs/delete/{id}", 1L))
                .andExpect(status().isNoContent());
    }
}