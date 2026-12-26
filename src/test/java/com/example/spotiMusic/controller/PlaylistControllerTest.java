package com.example.spotiMusic.controller;

import com.example.spotiMusic.dto.request.PlaylistCreateRequest;
import com.example.spotiMusic.dto.response.PlaylistResponse;
import com.example.spotiMusic.dto.response.SongResponse;
import com.example.spotiMusic.service.iservice.IPlaylistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.security.Principal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PlaylistController.class)
@AutoConfigureMockMvc(addFilters = false)
class PlaylistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IPlaylistService playlistService;

    @MockBean
    private com.example.spotiMusic.security.JwtService jwtService;

    @MockBean
    private com.example.spotiMusic.security.JwtAuthenticationFilter jwtAuthenticationFilter;

    // Helper method to mock Principal
    private Principal getMockPrincipal() {
        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn("testuser@gmail.com");
        return principal;
    }

    @Test
    void shouldCreatePlaylistSuccessfully() throws Exception {
        // Arrange
        PlaylistCreateRequest request = new PlaylistCreateRequest();
        request.setName("My Hits");
        PlaylistResponse response = PlaylistResponse.builder().id(1L).name("My Hits").build();

        when(playlistService.createPlaylist(any(PlaylistCreateRequest.class), eq("testuser@gmail.com")))
                .thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/playlists/create")
                        .principal(getMockPrincipal())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void shouldAddSongToPlaylist() throws Exception {
        // Arrange
        doNothing().when(playlistService).addSongToPlaylist(1L, 1L, "testuser@gmail.com");

        // Act & Assert
        mockMvc.perform(post("/api/playlists/{playlistId}/songs/{songId}", 1L, 1L)
                        .principal(getMockPrincipal()))
                .andExpect(status().isOk())
                .andExpect(content().string("Song added to playlist successfully."));
    }

    @Test
    void shouldRemoveSongFromPlaylist() throws Exception {
        // Arrange
        doNothing().when(playlistService).removeSongFromPlaylist(1L, 1L, "testuser@gmail.com");

        // Act & Assert
        mockMvc.perform(delete("/api/playlists/{playlistId}/songs/{songId}", 1L, 1L)
                        .principal(getMockPrincipal()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldGetMyPlaylists() throws Exception {
        // Arrange
        PlaylistResponse response = PlaylistResponse.builder().id(1L).build();
        when(playlistService.getUserPlaylists("testuser@gmail.com")).thenReturn(Arrays.asList(response));

        // Act & Assert
        mockMvc.perform(get("/api/users/me/playlists")
                        .principal(getMockPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void shouldGetPlaylistSongs() throws Exception {
        // Arrange
        SongResponse response = SongResponse.builder().id(1L).build();
        when(playlistService.getPlaylistSongs(1L, "testuser@gmail.com")).thenReturn(Arrays.asList(response));

        // Act & Assert
        mockMvc.perform(get("/api/playlists/{playlistId}/songs", 1L)
                        .principal(getMockPrincipal()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));
    }

    @Test
    void shouldDeletePlaylist() throws Exception {
        // Arrange
        doNothing().when(playlistService).deletePlaylist(1L, "testuser@gmail.com");

        // Act & Assert
        mockMvc.perform(delete("/api/playlists/delete/{id}", 1L)
                        .principal(getMockPrincipal()))
                .andExpect(status().isOk());
    }
}
