package com.example.spotiMusic.service.iservice;

import com.example.spotiMusic.dto.response.CountryResponse;
import java.util.List;

public interface ICountryService {
    List<CountryResponse> getAllCountries();
}