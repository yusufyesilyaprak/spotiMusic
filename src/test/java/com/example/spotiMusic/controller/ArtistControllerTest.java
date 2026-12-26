package com.example.spotiMusic.controller;

import com.example.spotiMusic.dto.request.ArtistCreateRequest;
import com.example.spotiMusic.dto.request.ArtistUpdateRequest;
import com.example.spotiMusic.dto.response.ArtistResponse;
import com.example.spotiMusic.service.iservice.IArtistService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ArtistController.class)
@AutoConfigureMockMvc(addFilters = false) // Bypasses Spring Security (JWT) for pure controller testing
class ArtistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IArtistService artistService;

    // Security beans mocked to prevent ApplicationContext loading failures
    @MockBean
    private com.example.spotiMusic.security.JwtService jwtService;

    @MockBean
    private com.example.spotiMusic.security.JwtAuthenticationFilter jwtAuthenticationFilter;

    // ==========================================
    // CREATE ARTIST TESTS
    // ==========================================

    @Test
    void shouldCreateArtistSuccessfully() throws Exception {
        // Arrange
        ArtistCreateRequest request = new ArtistCreateRequest();
        request.setName("The Weeknd");
        request.setBiography("Canadian singer, songwriter, and record producer.");

        ArtistResponse response = ArtistResponse.builder()
                .id(1L)
                .name("The Weeknd")
                .biography("Canadian singer, songwriter, and record producer.")
                .build();

        when(artistService.createArtist(any(ArtistCreateRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/artists/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("The Weeknd"));

        verify(artistService, times(1)).createArtist(any(ArtistCreateRequest.class));
    }

    // ==========================================
    // SEARCH ARTISTS TESTS
    // ==========================================

    @Test
    void shouldSearchArtistsByNameSuccessfully() throws Exception {
        // Arrange
        String searchKeyword = "Weeknd";
        ArtistResponse response = ArtistResponse.builder()
                .id(1L)
                .name("The Weeknd")
                .build();
        List<ArtistResponse> responses = Arrays.asList(response);

        when(artistService.searchArtistsByName(searchKeyword)).thenReturn(responses);

        // Act & Assert
        mockMvc.perform(get("/api/artists/search")
                        .param("name", searchKeyword))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].name").value("The Weeknd"));

        verify(artistService, times(1)).searchArtistsByName(searchKeyword);
    }

    // ==========================================
    // GET ALL ARTISTS TESTS
    // ==========================================

    @Test
    void shouldGetAllArtistsSuccessfully() throws Exception {
        // Arrange
        ArtistResponse response1 = ArtistResponse.builder().id(1L).name("Drake").build();
        ArtistResponse response2 = ArtistResponse.builder().id(2L).name("The Weeknd").build();
        List<ArtistResponse> artists = Arrays.asList(response1, response2);

        when(artistService.getAllArtists()).thenReturn(artists);

        // Act & Assert
        mockMvc.perform(get("/api/artists/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Drake"))
                .andExpect(jsonPath("$[1].name").value("The Weeknd"));

        verify(artistService, times(1)).getAllArtists();
    }

    // ==========================================
    // GET ARTIST BY ID TESTS
    // ==========================================

    @Test
    void shouldGetArtistByIdSuccessfully() throws Exception {
        // Arrange
        Long artistId = 1L;
        ArtistResponse response = ArtistResponse.builder()
                .id(artistId)
                .name("Drake")
                .biography("Canadian rapper")
                .build();

        when(artistService.getArtistById(artistId)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/artists/getById/{id}", artistId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(artistId))
                .andExpect(jsonPath("$.name").value("Drake"));

        verify(artistService, times(1)).getArtistById(artistId);
    }

    // ==========================================
    // UPDATE ARTIST TESTS
    // ==========================================

    @Test
    void shouldUpdateArtistSuccessfully() throws Exception {
        // Arrange
        Long artistId = 1L;
        ArtistUpdateRequest request = new ArtistUpdateRequest();
        request.setName("Updated Drake");
        request.setBiography("Updated bio");

        ArtistResponse response = ArtistResponse.builder()
                .id(artistId)
                .name("Updated Drake")
                .biography("Updated bio")
                .build();

        when(artistService.updateArtist(eq(artistId), any(ArtistUpdateRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(put("/api/artists/update/{id}", artistId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Drake"));

        verify(artistService, times(1)).updateArtist(eq(artistId), any(ArtistUpdateRequest.class));
    }

    // ==========================================
    // DELETE ARTIST TESTS
    // ==========================================

    @Test
    void shouldDeleteArtistSuccessfully() throws Exception {
        // Arrange
        Long artistId = 1L;
        doNothing().when(artistService).deleteArtist(artistId);

        // Act & Assert
        mockMvc.perform(delete("/api/artists/delete/{id}", artistId))
                .andExpect(status().isNoContent());

        verify(artistService, times(1)).deleteArtist(artistId);
    }
}