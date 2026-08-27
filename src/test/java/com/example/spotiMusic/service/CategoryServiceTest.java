package com.example.spotiMusic.service;

import com.example.spotiMusic.dto.request.CategoryCreateRequest;
import com.example.spotiMusic.dto.request.CategoryUpdateRequest;
import com.example.spotiMusic.dto.response.CategoryResponse;
import com.example.spotiMusic.entity.CategoryEntity;
import com.example.spotiMusic.exception.CategoryAlreadyExistsException;
import com.example.spotiMusic.exception.CategoryNotFoundException;
import com.example.spotiMusic.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    // ==========================================
    // CREATE CATEGORY TESTS
    // ==========================================

    @Test
    void shouldCreateCategorySuccessfully() {
        // Arrange
        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Pop");
        request.setDescription("Pop music category");

        CategoryEntity savedEntity = CategoryEntity.builder()
                .id(1L)
                .name("Pop")
                .description("Pop music category")
                .build();

        when(categoryRepository.existsByName(request.getName())).thenReturn(false);
        when(categoryRepository.save(any(CategoryEntity.class))).thenReturn(savedEntity);

        // Act
        CategoryResponse response = categoryService.createCategory(request);

        // Assert
        assertNotNull(response);
        assertEquals("Pop", response.getName());
        verify(categoryRepository, times(1)).existsByName(request.getName());
        verify(categoryRepository, times(1)).save(any(CategoryEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingExistingCategory() {
        // Arrange
        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Pop");

        when(categoryRepository.existsByName(request.getName())).thenReturn(true);

        // Act & Assert
        assertThrows(CategoryAlreadyExistsException.class, () -> {
            categoryService.createCategory(request);
        });

        verify(categoryRepository, never()).save(any(CategoryEntity.class));
    }

    // ==========================================
    // GET CATEGORY BY ID TESTS
    // ==========================================

    @Test
    void shouldGetCategoryByIdSuccessfully() {
        // Arrange
        Long categoryId = 1L;
        CategoryEntity entity = CategoryEntity.builder()
                .id(categoryId)
                .name("Rock")
                .description("Rock music category")
                .build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(entity));

        // Act
        CategoryResponse response = categoryService.getCategoryById(categoryId);

        // Assert
        assertNotNull(response);
        assertEquals("Rock", response.getName());
        verify(categoryRepository, times(1)).findById(categoryId);
    }

    @Test
    void shouldThrowExceptionWhenGetCategoryByIdNotFound() {
        // Arrange
        Long categoryId = 99L;
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CategoryNotFoundException.class, () -> {
            categoryService.getCategoryById(categoryId);
        });
    }

    // ==========================================
    // GET ALL CATEGORIES TESTS
    // ==========================================

    @Test
    void shouldGetAllCategoriesSuccessfully() {
        // Arrange
        CategoryEntity category1 = CategoryEntity.builder().id(1L).name("Pop").build();
        CategoryEntity category2 = CategoryEntity.builder().id(2L).name("Rock").build();

        when(categoryRepository.findAll()).thenReturn(Arrays.asList(category1, category2));

        // Act
        List<CategoryResponse> responses = categoryService.getAllCategories();

        // Assert
        assertNotNull(responses);
        assertEquals(2, responses.size());
        verify(categoryRepository, times(1)).findAll();
    }

    // ==========================================
    // UPDATE CATEGORY TESTS
    // ==========================================

    @Test
    void shouldUpdateCategorySuccessfullyWhenNameRemainsTheSame() {
        // Arrange
        Long categoryId = 1L;
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("Same Name");
        request.setDescription("Updated description");

        CategoryEntity existingEntity = CategoryEntity.builder()
                .id(categoryId)
                .name("Same Name")
                .description("Old description")
                .build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingEntity));
        when(categoryRepository.save(any(CategoryEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CategoryResponse response = categoryService.updateCategory(categoryId, request);

        // Assert
        assertNotNull(response);
        assertEquals("Same Name", response.getName());
        assertEquals("Updated description", response.getDescription());
        verify(categoryRepository, never()).existsByName(anyString());
        verify(categoryRepository, times(1)).save(any(CategoryEntity.class));
    }

    @Test
    void shouldUpdateCategorySuccessfullyWhenNameChangesAndIsNotTaken() {
        // Arrange
        Long categoryId = 1L;
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("New Name");
        request.setDescription("Updated description");

        CategoryEntity existingEntity = CategoryEntity.builder()
                .id(categoryId)
                .name("Old Name")
                .description("Old description")
                .build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingEntity));
        when(categoryRepository.existsByName(request.getName())).thenReturn(false);
        when(categoryRepository.save(any(CategoryEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        CategoryResponse response = categoryService.updateCategory(categoryId, request);

        // Assert
        assertNotNull(response);
        assertEquals("New Name", response.getName());
        assertEquals("Updated description", response.getDescription());
        verify(categoryRepository, times(1)).existsByName(request.getName());
        verify(categoryRepository, times(1)).save(any(CategoryEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentCategory() {
        // Arrange
        Long categoryId = 99L;
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("New Name");

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CategoryNotFoundException.class, () -> {
            categoryService.updateCategory(categoryId, request);
        });

        verify(categoryRepository, never()).save(any(CategoryEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdatingCategoryWithExistingName() {
        // Arrange
        Long categoryId = 1L;
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("Taken Name");

        CategoryEntity existingEntity = CategoryEntity.builder()
                .id(categoryId)
                .name("Old Name")
                .build();

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(existingEntity));
        when(categoryRepository.existsByName(request.getName())).thenReturn(true);

        // Act & Assert
        assertThrows(CategoryAlreadyExistsException.class, () -> {
            categoryService.updateCategory(categoryId, request);
        });

        verify(categoryRepository, never()).save(any(CategoryEntity.class));
    }

    // ==========================================
    // DELETE CATEGORY TESTS
    // ==========================================

    @Test
    void shouldDeleteCategorySuccessfully() {
        // Arrange
        Long categoryId = 1L;
        when(categoryRepository.existsById(categoryId)).thenReturn(true);
        doNothing().when(categoryRepository).deleteById(categoryId);

        // Act
        categoryService.deleteCategory(categoryId);

        // Assert
        verify(categoryRepository, times(1)).existsById(categoryId);
        verify(categoryRepository, times(1)).deleteById(categoryId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentCategory() {
        // Arrange
        Long categoryId = 99L;
        when(categoryRepository.existsById(categoryId)).thenReturn(false);

        // Act & Assert
        assertThrows(CategoryNotFoundException.class, () -> {
            categoryService.deleteCategory(categoryId);
        });

        verify(categoryRepository, never()).deleteById(anyLong());
    }
}