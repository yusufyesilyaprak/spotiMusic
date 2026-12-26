package com.example.spotiMusic.mapper;

import com.example.spotiMusic.dto.request.CategoryCreateRequest;
import com.example.spotiMusic.dto.response.CategoryResponse;
import com.example.spotiMusic.entity.CategoryEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CategoryMapperTest {

    @Test
    void shouldMapCategoryCreateRequestToEntity() {
        // Arrange
        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Pop");
        request.setDescription("Pop music category");

        // Act
        CategoryEntity entity = CategoryMapper.toEntity(request);

        // Assert
        assertNotNull(entity);
        assertEquals("Pop", entity.getName());
        assertEquals("Pop music category", entity.getDescription());
        assertNotNull(entity.getCreatedDate());
    }

    @Test
    void shouldReturnNullWhenCategoryCreateRequestIsNull() {
        // Act
        CategoryEntity entity = CategoryMapper.toEntity(null);

        // Assert
        assertNull(entity);
    }

    @Test
    void shouldMapCategoryEntityToResponse() {
        // Arrange
        CategoryEntity entity = CategoryEntity.builder()
                .id(1L)
                .name("Rock")
                .description("Rock music category")
                .createdDate(LocalDateTime.now())
                .build();

        // Act
        CategoryResponse response = CategoryMapper.toResponse(entity);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Rock", response.getName());
        assertEquals("Rock music category", response.getDescription());
        assertEquals(entity.getCreatedDate(), response.getCreatedDate());
    }

    @Test
    void shouldReturnNullWhenCategoryEntityIsNull() {
        // Act
        CategoryResponse response = CategoryMapper.toResponse(null);

        // Assert
        assertNull(response);
    }

    @Test
    void shouldCoverDefaultConstructor() {
        CategoryMapper mapper = new CategoryMapper();
        assertNotNull(mapper);
    }
}