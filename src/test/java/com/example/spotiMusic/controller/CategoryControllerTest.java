package com.example.spotiMusic.controller;

import com.example.spotiMusic.dto.request.CategoryCreateRequest;
import com.example.spotiMusic.dto.request.CategoryUpdateRequest;
import com.example.spotiMusic.dto.response.CategoryResponse;
import com.example.spotiMusic.service.iservice.ICategoryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@AutoConfigureMockMvc(addFilters = false) // Bypasses Spring Security (JWT) for pure controller testing
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ICategoryService categoryService;

    @MockBean
    private com.example.spotiMusic.security.JwtService jwtService;

    @MockBean
    private com.example.spotiMusic.security.JwtAuthenticationFilter jwtAuthenticationFilter;

    // ==========================================
    // CREATE CATEGORY TESTS
    // ==========================================

    @Test
    void shouldCreateCategorySuccessfully() throws Exception {
        // Arrange
        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Pop");
        request.setDescription("Pop music category");

        CategoryResponse response = CategoryResponse.builder()
                .id(1L)
                .name("Pop")
                .description("Pop music category")
                .build();

        when(categoryService.createCategory(any(CategoryCreateRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/categories/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Pop"));

        verify(categoryService, times(1)).createCategory(any(CategoryCreateRequest.class));
    }

    // ==========================================
    // GET CATEGORY BY ID TESTS
    // ==========================================

    @Test
    void shouldGetCategoryByIdSuccessfully() throws Exception {
        // Arrange
        Long categoryId = 1L;
        CategoryResponse response = CategoryResponse.builder()
                .id(categoryId)
                .name("Rock")
                .description("Rock music category")
                .build();

        when(categoryService.getCategoryById(categoryId)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/categories/getById/{id}", categoryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoryId))
                .andExpect(jsonPath("$.name").value("Rock"));

        verify(categoryService, times(1)).getCategoryById(categoryId);
    }

    // ==========================================
    // GET ALL CATEGORIES TESTS
    // ==========================================

    @Test
    void shouldGetAllCategoriesSuccessfully() throws Exception {
        // Arrange
        CategoryResponse response1 = CategoryResponse.builder().id(1L).name("Pop").build();
        CategoryResponse response2 = CategoryResponse.builder().id(2L).name("Rock").build();
        List<CategoryResponse> categories = Arrays.asList(response1, response2);

        when(categoryService.getAllCategories()).thenReturn(categories);

        // Act & Assert
        mockMvc.perform(get("/api/categories/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Pop"))
                .andExpect(jsonPath("$[1].name").value("Rock"));

        verify(categoryService, times(1)).getAllCategories();
    }

    // ==========================================
    // UPDATE CATEGORY TESTS
    // ==========================================

    @Test
    void shouldUpdateCategorySuccessfully() throws Exception {
        // Arrange
        Long categoryId = 1L;
        CategoryUpdateRequest request = new CategoryUpdateRequest();
        request.setName("Updated Pop");
        request.setDescription("Updated description");

        CategoryResponse response = CategoryResponse.builder()
                .id(categoryId)
                .name("Updated Pop")
                .description("Updated description")
                .build();

        when(categoryService.updateCategory(eq(categoryId), any(CategoryUpdateRequest.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(put("/api/categories/update/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Pop"));

        verify(categoryService, times(1)).updateCategory(eq(categoryId), any(CategoryUpdateRequest.class));
    }

    // ==========================================
    // DELETE CATEGORY TESTS
    // ==========================================

    @Test
    void shouldDeleteCategorySuccessfully() throws Exception {
        // Arrange
        Long categoryId = 1L;
        doNothing().when(categoryService).deleteCategory(categoryId);

        // Act & Assert
        mockMvc.perform(delete("/api/categories/delete/{id}", categoryId))
                .andExpect(status().isNoContent());

        verify(categoryService, times(1)).deleteCategory(categoryId);
    }
}