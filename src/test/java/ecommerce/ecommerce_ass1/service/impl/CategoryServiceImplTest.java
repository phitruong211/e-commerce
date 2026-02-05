package ecommerce.ecommerce_ass1.service.impl;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.mapper.CategoryMapper;
import ecommerce.ecommerce_ass1.model.dto.category.request.CategoryRequestDTO;
import ecommerce.ecommerce_ass1.model.dto.category.response.CategoryResponseDTO;
import ecommerce.ecommerce_ass1.model.entity.CategoryEntity;
import ecommerce.ecommerce_ass1.repository.CategoryRepository;
import ecommerce.ecommerce_ass1.service.category.CategoryServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    // ============ insertCategory Tests ============
    @Test
    void insertCategory_Success() {
        // Given
        CategoryRequestDTO request = new CategoryRequestDTO("Electronics");
        CategoryEntity entity = new CategoryEntity();
        entity.setCategoryName("electronics");

        when(categoryRepository.findByCategoryName("electronics")).thenReturn(Optional.empty());
        when(categoryMapper.toEntity(request)).thenReturn(entity);
        when(categoryMapper.toResponse(entity)).thenReturn(new CategoryResponseDTO(UUID.randomUUID(), "Electronics"));

        // When
        CategoryResponseDTO result = categoryService.insertCategory(request);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals("Electronics", result.categoryName());
        verify(categoryRepository).save(any());
    }

    @Test
    void insertCategory_DuplicateName_ThrowException() {
        // Given
        CategoryRequestDTO request = new CategoryRequestDTO("Electronics");
        when(categoryRepository.findByCategoryName("electronics")).thenReturn(Optional.of(new CategoryEntity()));

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.insertCategory(request));
    }

    @Test
    void insertCategory_NullRequest_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.insertCategory(null));
    }

    // ============ updateCategory Tests ============
    @Test
    void updateCategory_Success() {
        // Given
        UUID id = UUID.randomUUID();
        CategoryRequestDTO request = new CategoryRequestDTO("Updated Category");
        CategoryEntity existingEntity = new CategoryEntity();
        existingEntity.setId(id);
        existingEntity.setCategoryName("old category");

        when(categoryRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(categoryRepository.findByCategoryName("updated category")).thenReturn(Optional.empty());
        when(categoryMapper.toUpdateEntity(request, existingEntity)).thenReturn(existingEntity);
        when(categoryMapper.toResponse(existingEntity)).thenReturn(new CategoryResponseDTO(id, "Updated Category"));

        // When
        CategoryResponseDTO result = categoryService.updateCategory(id, request);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals("Updated Category", result.categoryName());
        verify(categoryRepository).save(existingEntity);
    }

    @Test
    void updateCategory_SameName_Success() {
        // Given
        UUID id = UUID.randomUUID();
        CategoryRequestDTO request = new CategoryRequestDTO("Electronics");
        CategoryEntity existingEntity = new CategoryEntity();
        existingEntity.setId(id);
        existingEntity.setCategoryName("electronics");

        when(categoryRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(categoryMapper.toUpdateEntity(request, existingEntity)).thenReturn(existingEntity);
        when(categoryMapper.toResponse(existingEntity)).thenReturn(new CategoryResponseDTO(id, "Electronics"));

        // When
        CategoryResponseDTO result = categoryService.updateCategory(id, request);

        // Then
        Assertions.assertNotNull(result);
        verify(categoryRepository).save(existingEntity);
    }

    @Test
    void updateCategory_NotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        CategoryRequestDTO request = new CategoryRequestDTO("New Category");
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.updateCategory(id, request));
    }

    @Test
    void updateCategory_DuplicateName_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        CategoryRequestDTO request = new CategoryRequestDTO("Electronics");
        CategoryEntity existingEntity = new CategoryEntity();
        existingEntity.setId(id);
        existingEntity.setCategoryName("books");

        when(categoryRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(categoryRepository.findByCategoryName("electronics")).thenReturn(Optional.of(new CategoryEntity()));

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.updateCategory(id, request));
    }

    @Test
    void updateCategory_NullId_ThrowException() {
        // Given
        CategoryRequestDTO request = new CategoryRequestDTO("Category");

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.updateCategory(null, request));
    }

    @Test
    void updateCategory_NullRequest_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.updateCategory(id, null));
    }

    // ============ deleteCategory Tests ============
    @Test
    void deleteCategory_Success() {
        // Given
        UUID id = UUID.randomUUID();
        CategoryEntity entity = new CategoryEntity();
        when(categoryRepository.findById(id)).thenReturn(Optional.of(entity));

        // When
        categoryService.deleteCategory(id);

        // Then
        verify(categoryRepository).delete(entity);
    }

    @Test
    void deleteCategory_NotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.deleteCategory(id));
    }

    @Test
    void deleteCategory_NullId_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.deleteCategory(null));
    }

    // ============ getCategoryById Tests ============
    @Test
    void getCategoryById_Success() {
        // Given
        UUID id = UUID.randomUUID();
        CategoryEntity entity = new CategoryEntity();
        entity.setId(id);
        entity.setCategoryName("Electronics");
        when(categoryRepository.findById(id)).thenReturn(Optional.of(entity));

        // When
        CategoryEntity result = categoryService.getCategoryById(id);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(id, result.getId());
    }

    @Test
    void getCategoryById_NotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.getCategoryById(id));
    }

    // ============ getCategoryByName Tests ============
    @Test
    void getCategoryByName_Success() {
        // Given
        String name = "Electronics";
        CategoryEntity entity = new CategoryEntity();
        entity.setCategoryName(name);
        when(categoryRepository.findByCategoryName(name)).thenReturn(Optional.of(entity));

        // When
        CategoryEntity result = categoryService.getCategoryByName(name);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(name, result.getCategoryName());
    }

    @Test
    void getCategoryByName_NotFound_ThrowException() {
        // Given
        String name = "NonExistent";
        when(categoryRepository.findByCategoryName(name)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.getCategoryByName(name));
    }

    // ============ getAllCategories Tests ============
    @Test
    void getAllCategories_Success() {
        // Given
        List<CategoryEntity> entities = new ArrayList<>();
        CategoryEntity entity1 = new CategoryEntity();
        entity1.setId(UUID.randomUUID());
        entity1.setCategoryName("Electronics");
        CategoryEntity entity2 = new CategoryEntity();
        entity2.setId(UUID.randomUUID());
        entity2.setCategoryName("Books");
        entities.add(entity1);
        entities.add(entity2);

        when(categoryRepository.findAll()).thenReturn(entities);
        when(categoryMapper.toResponse(entity1)).thenReturn(new CategoryResponseDTO(entity1.getId(), "Electronics"));
        when(categoryMapper.toResponse(entity2)).thenReturn(new CategoryResponseDTO(entity2.getId(), "Books"));

        // When
        List<CategoryResponseDTO> result = categoryService.getAllCategories();

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.size());
        Assertions.assertEquals("Electronics", result.get(0).categoryName());
        Assertions.assertEquals("Books", result.get(1).categoryName());
    }

    @Test
    void getAllCategories_EmptyList_ThrowException() {
        // Given
        when(categoryRepository.findAll()).thenReturn(new ArrayList<>());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.getAllCategories());
    }

    // ============ getCategoryResponseById Tests ============
    @Test
    void getCategoryResponseById_Success() {
        // Given
        UUID id = UUID.randomUUID();
        CategoryEntity entity = new CategoryEntity();
        entity.setId(id);
        entity.setCategoryName("Electronics");

        when(categoryRepository.findById(id)).thenReturn(Optional.of(entity));
        when(categoryMapper.toResponse(entity)).thenReturn(new CategoryResponseDTO(id, "Electronics"));

        // When
        CategoryResponseDTO result = categoryService.getCategoryResponseById(id);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(id, result.id());
        Assertions.assertEquals("Electronics", result.categoryName());
    }

    @Test
    void getCategoryResponseById_NotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.getCategoryResponseById(id));
    }

    @Test
    void getCategoryResponseById_NullId_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> categoryService.getCategoryResponseById(null));
    }
}