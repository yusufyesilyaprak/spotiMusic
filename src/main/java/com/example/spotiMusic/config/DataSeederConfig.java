package com.example.spotiMusic.config;

import com.example.spotiMusic.entity.UserEntity;
import com.example.spotiMusic.enums.Role;
import com.example.spotiMusic.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeederConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@spotimusic.com").isEmpty()) {
            UserEntity admin = UserEntity.builder()
                    .firstName("Sistem")
                    .lastName("Admin")
                    .email("admin@spotimusic.com")
                    .password(passwordEncoder.encode("admin1234"))
                    .role(Role.ADMIN)
                    .active(true)
                    .build();

            userRepository.save(admin);
            System.out.println("Admin account saccesfully saved!");
        }
    }
}