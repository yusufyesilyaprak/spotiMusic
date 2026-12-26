package com.example.spotiMusic.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private static final String SECRET_KEY = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET_KEY);
    }

    @Test
    void shouldGenerateTokenSuccessfully() {
        // Arrange
        String email = "testuser@gmail.com";

        // Act
        String token = jwtService.generateToken(email);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void shouldGenerateRandomKeyWhenSecretIsBlank() {
        // Arrange
        String email = "testuser@gmail.com";
        JwtService randomKeyService = new JwtService("");

        // Act
        String token = randomKeyService.generateToken(email);

        // Assert
        assertTrue(randomKeyService.isTokenValid(token, email));
        assertThrows(SignatureException.class, () -> jwtService.extractUserEmail(token));
    }

    @Test
    void shouldGenerateTokenWithExtraClaims() {
        // Arrange
        String email = "testuser@gmail.com";
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "ADMIN");

        // Act
        String token = jwtService.generateToken(extraClaims, email);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void shouldExtractUserEmailFromToken() {
        // Arrange
        String expectedEmail = "testuser@gmail.com";
        String token = jwtService.generateToken(expectedEmail);

        // Act
        String extractedEmail = jwtService.extractUserEmail(token);

        // Assert
        assertEquals(expectedEmail, extractedEmail);
    }

    @Test
    void shouldValidateTokenWhenEmailMatchesAndNotExpired() {
        // Arrange
        String email = "validuser@gmail.com";
        String token = jwtService.generateToken(email);

        // Act
        boolean isValid = jwtService.isTokenValid(token, email);

        // Assert
        assertTrue(isValid);
    }

    @Test
    void shouldReturnFalseWhenTokenEmailDoesNotMatch() {
        // Arrange
        String tokenEmail = "tokenuser@gmail.com";
        String requestedEmail = "differentuser@gmail.com";
        String token = jwtService.generateToken(tokenEmail);

        // Act
        boolean isValid = jwtService.isTokenValid(token, requestedEmail);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void shouldThrowExceptionWhenTokenIsExpired() {
        // Arrange
        String email = "expireduser@gmail.com";
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        Key key = Keys.hmacShaKeyFor(keyBytes);

        // Create a token that expired 1 second ago to force the expired branch
        String expiredToken = Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date(System.currentTimeMillis() - 10000))
                .setExpiration(new Date(System.currentTimeMillis() - 1000))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        // Act & Assert

        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.isTokenValid(expiredToken, email);
        });
    }
}
