package com.example.spotiMusic.controller;

import com.example.spotiMusic.dto.response.CountryResponse;
import com.example.spotiMusic.service.iservice.ICountryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CountryController.class)
@AutoConfigureMockMvc(addFilters = false)
class CountryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ICountryService countryService;

    @MockBean
    private com.example.spotiMusic.security.JwtService jwtService;

    @MockBean
    private com.example.spotiMusic.security.JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void shouldGetAllCountriesSuccessfully() throws Exception {
        // Arrange
        CountryResponse response1 = CountryResponse.builder().id(1L).name("Turkey").build();
        List<CountryResponse> countries = Arrays.asList(response1);

        when(countryService.getAllCountries()).thenReturn(countries);

        // Act & Assert
        mockMvc.perform(get("/api/countries/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1))
                .andExpect(jsonPath("$[0].name").value("Turkey"));

        verify(countryService, times(1)).getAllCountries();
    }
}