package com.example.spotiMusic.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Runs the real security filters and the in-memory database, without mocks.
@SpringBootTest
@AutoConfigureMockMvc
class AccessRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        userToken = registerAndLogin();
        adminToken = login("admin@spotimusic.com", "admin1234");
    }

    @Test
    void anyoneCanReadSongs() throws Exception {
        mockMvc.perform(get("/api/songs/getAll")).andExpect(status().isOk());
    }

    @Test
    void userCannotChangeSongsArtistsOrCategories() throws Exception {
        for (String path : new String[]{"songs", "artists", "categories"}) {
            mockMvc.perform(delete("/api/" + path + "/delete/1").header("Authorization", userToken))
                    .andExpect(status().isForbidden());
        }
        mockMvc.perform(post("/api/categories/create").header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("name", "Blues"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateAndDeleteCategory() throws Exception {
        String name = "Category " + UUID.randomUUID();
        long id = createdId(mockMvc.perform(post("/api/categories/create").header("Authorization", adminToken)
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("name", name))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());

        mockMvc.perform(delete("/api/categories/delete/" + id).header("Authorization", adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void onlyOwnerCanDeletePlaylist() throws Exception {
        long id = createdId(mockMvc.perform(post("/api/playlists/create").header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("name", "My playlist"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
        mockMvc.perform(post("/api/playlists/" + id + "/songs/1").header("Authorization", userToken))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/playlists/delete/" + id).header("Authorization", registerAndLogin()))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/playlists/delete/" + id).header("Authorization", userToken))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/playlists/delete/" + id).header("Authorization", userToken))
                .andExpect(status().isNotFound());
    }

    private String registerAndLogin() throws Exception {
        String email = UUID.randomUUID() + "@example.com";
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("firstName", "Test", "lastName", "User",
                                "email", email, "password", "password123"))))
                .andExpect(status().isCreated());
        return login(email, "password123");
    }

    private String login(String email, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + objectMapper.readTree(body).get("accessToken").asText();
    }

    private long createdId(String body) throws Exception {
        return objectMapper.readTree(body).get("id").asLong();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }
}
