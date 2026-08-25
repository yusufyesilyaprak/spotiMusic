package com.example.spotiMusic.repository;

import com.example.spotiMusic.entity.CountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CountryRepository extends JpaRepository<CountryEntity, Long> {
    boolean existsByName(String name);
}