package com.example.spotiMusic.service;

import com.example.spotiMusic.dto.request.LoginRequest;
import com.example.spotiMusic.dto.request.RegisterRequest;
import com.example.spotiMusic.dto.response.LoginResponse;
import com.example.spotiMusic.dto.response.RegisterResponse;
import com.example.spotiMusic.entity.UserEntity;
import com.example.spotiMusic.enums.Role;
import com.example.spotiMusic.exception.EmailAlreadyExistsException;
import com.example.spotiMusic.exception.InvalidCredentialsException;
import com.example.spotiMusic.repository.UserRepository;
import com.example.spotiMusic.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    // ==========================================
    // REGISTER TESTS
    // ==========================================

    @Test
    void shouldRegisterUserSuccessfully() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("johndoe@gmail.com");
        request.setPassword("securePassword123");

        UserEntity savedUser = UserEntity.builder()
                .id(1L)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password("encodedPassword")
                .role(Role.USER)
                .active(true)
                .build();

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenReturn(savedUser);

        // Act
        RegisterResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals("johndoe@gmail.com", response.getEmail());
        assertEquals(Role.USER, response.getRole());

        verify(userRepository, times(1)).existsByEmail(request.getEmail());
        verify(passwordEncoder, times(1)).encode(request.getPassword());

        // Verify that the entity sent to the repository has the correct default values
        verify(userRepository, times(1)).save(argThat(user ->
                user.getRole() == Role.USER &&
                        user.getActive() == true &&
                        user.getPassword().equals("encodedPassword")
        ));
    }

    @Test
    void shouldThrowExceptionWhenRegisteringWithExistingEmail() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setEmail("taken@gmail.com");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // Act & Assert
        assertThrows(EmailAlreadyExistsException.class, () -> {
            authService.register(request);
        });

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    // ==========================================
    // LOGIN TESTS
    // ==========================================

    @Test
    void shouldLoginSuccessfully() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("johndoe@gmail.com");
        request.setPassword("securePassword123");

        UserEntity userEntity = UserEntity.builder()
                .id(1L)
                .email(request.getEmail())
                .password("encodedPassword")
                .role(Role.USER)
                .build();

        String expectedToken = "mocked.jwt.token";

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.matches(request.getPassword(), userEntity.getPassword())).thenReturn(true);
        when(jwtService.generateToken(userEntity.getEmail())).thenReturn(expectedToken);

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals(expectedToken, response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(Role.USER, response.getRole());

        verify(userRepository, times(1)).findByEmail(request.getEmail());
        verify(passwordEncoder, times(1)).matches(request.getPassword(), userEntity.getPassword());
        verify(jwtService, times(1)).generateToken(userEntity.getEmail());
    }

    @Test
    void shouldThrowExceptionWhenLoginEmailNotFound() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("notfound@gmail.com");
        request.setPassword("anyPassword");

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> {
            authService.login(request);
        });

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    void shouldThrowExceptionWhenLoginPasswordIsIncorrect() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("johndoe@gmail.com");
        request.setPassword("wrongPassword");

        UserEntity userEntity = UserEntity.builder()
                .email(request.getEmail())
                .password("encodedPassword")
                .build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(userEntity));
        // Simulate password mismatch
        when(passwordEncoder.matches(request.getPassword(), userEntity.getPassword())).thenReturn(false);

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> {
            authService.login(request);
        });

        verify(jwtService, never()).generateToken(anyString());
    }
}