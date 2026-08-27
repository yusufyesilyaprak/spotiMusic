package com.example.spotiMusic.service;

import com.example.spotiMusic.dto.response.CountryResponse;
import com.example.spotiMusic.entity.CountryEntity;
import com.example.spotiMusic.repository.CountryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CountryServiceTest {

    @Mock
    private CountryRepository countryRepository;

    @InjectMocks
    private CountryService countryService;

    // ==========================================
    // GET ALL COUNTRIES TESTS
    // ==========================================

    @Test
    void shouldGetAllCountriesSuccessfully() {
        // Arrange
        CountryEntity country1 = CountryEntity.builder().id(1L).name("United States").build();
        CountryEntity country2 = CountryEntity.builder().id(2L).name("United Kingdom").build();

        when(countryRepository.findAll()).thenReturn(Arrays.asList(country1, country2));

        // Act
        List<CountryResponse> responses = countryService.getAllCountries();

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());

        // Verify mapping correctness
        assertEquals(1L, responses.get(0).getId());
        assertEquals("United States", responses.get(0).getName());
        assertEquals(2L, responses.get(1).getId());
        assertEquals("United Kingdom", responses.get(1).getName());

        verify(countryRepository, times(1)).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoCountriesExist() {
        // Arrange
        when(countryRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<CountryResponse> responses = countryService.getAllCountries();

        // Assert
        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(countryRepository, times(1)).findAll();
    }
}