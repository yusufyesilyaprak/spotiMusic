package com.example.spotiMusic.controller;

import com.example.spotiMusic.dto.request.LoginRequest;
import com.example.spotiMusic.dto.request.RegisterRequest;
import com.example.spotiMusic.dto.response.LoginResponse;
import com.example.spotiMusic.dto.response.RegisterResponse;
import com.example.spotiMusic.enums.Role;
import com.example.spotiMusic.service.iservice.IAuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IAuthService authService;

    @MockBean
    private com.example.spotiMusic.security.JwtService jwtService;

    @MockBean
    private com.example.spotiMusic.security.JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void shouldRegisterSuccessfully() throws Exception {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@gmail.com");
        request.setPassword("password");
        request.setFirstName("Test");
        request.setLastName("User");

        RegisterResponse response = RegisterResponse.builder().id(1L).email("test@gmail.com").build();
        when(authService.register(any(RegisterRequest.class))).thenReturn(response);
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test@gmail.com"));
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("test@gmail.com");
        request.setPassword("password");

        LoginResponse response = LoginResponse.builder()
                .accessToken("mock-jwt-token")
                .tokenType("Bearer")
                .role(Role.USER)
                .build();

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("mock-jwt-token"))
                .andExpect(jsonPath("$.role").value("USER"));
    }
}