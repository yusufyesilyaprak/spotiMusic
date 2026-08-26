package com.example.spotiMusic.config;

import com.example.spotiMusic.entity.*;
import com.example.spotiMusic.enums.Role;
import com.example.spotiMusic.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeederConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CountryRepository countryRepository;
    private final CategoryRepository categoryRepository;
    private final ArtistRepository artistRepository;
    private final SongRepository songRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // 1. ADD ADMIN ACCOUNT
        if (userRepository.findByEmail("admin@spotimusic.com").isEmpty()) {
            userRepository.save(UserEntity.builder()
                    .firstName("System")
                    .lastName("Administrator")
                    .email("admin@spotimusic.com")
                    .password(passwordEncoder.encode("admin1234"))
                    .role(Role.ADMIN)
                    .active(true)
                    .build());
            System.out.println("--> Founder Admin account created.");
        }

        // 2. ADD COUNTRIES
        List<String> countries = List.of("Turkey", "Canada", "USA", "Germany", "France", "Italy", "Spain", "United Kingdom", "Japan", "Brazil");
        for (String countryName : countries) {
            if (!countryRepository.existsByName(countryName)) {
                countryRepository.save(CountryEntity.builder().name(countryName).build());
            }
        }

        // 3. ADD CATEGORIES
        List<String> categories = List.of("Pop", "Rock", "Rap", "Jazz", "Electronic");
        for (String categoryName : categories) {
            if (!categoryRepository.existsByName(categoryName)) {
                categoryRepository.save(CategoryEntity.builder()
                        .name(categoryName)
                        .description(categoryName + " music genre")
                        .build());
            }
        }

        // 4. ADD ARTISTS
        List<String> artists = List.of("Tarkan", "Sezen Aksu", "Manga", "Ceza", "Mor ve Ötesi");
        for (String artistName : artists) {
            if (!artistRepository.existsByName(artistName)) {
                artistRepository.save(ArtistEntity.builder()
                        .name(artistName)
                        .country("Turkey")
                        .biography(artistName + " official artist profile.")
                        .build());
            }
        }

// 5. ADD SAMPLE SONGS
        // YYYY-MM-DD
        addSongIfNotExists("Kış Güneşi", 235, "Tarkan", "Pop", "1994-05-17");
        addSongIfNotExists("Şımarık", 195, "Tarkan", "Pop", "1997-07-16");
        addSongIfNotExists("Bir Kadın Çizeceksin", 240, "Manga", "Rock", "2004-12-14");
        addSongIfNotExists("Yerli Plaka", 260, "Ceza", "Rap", "2006-08-29");
        addSongIfNotExists("Firuze", 310, "Sezen Aksu", "Pop", "1982-11-01");
        addSongIfNotExists("Cambaz", 255, "Mor ve Ötesi", "Rock", "2004-05-01");

        System.out.println("--> Initial data (Countries, Categories, Artists, Songs) successfully checked and added!");
    }

    // Helper method updated to include releaseDate
    private void addSongIfNotExists(String songName, int duration, String artistName, String categoryName, String releaseDateStr) {
        if (!songRepository.existsByName(songName)) {
            ArtistEntity artist = artistRepository.findByName(artistName).orElse(null);
            CategoryEntity category = categoryRepository.findByName(categoryName).orElse(null);

            if (artist != null && category != null) {
                songRepository.save(SongEntity.builder()
                        .name(songName)
                        .duration(duration)
                        .releaseDate(java.time.LocalDate.parse(releaseDateStr))
                        .active(true)
                        .artist(artist)
                        .category(category)
                        .build());
            }
        }
    }
}