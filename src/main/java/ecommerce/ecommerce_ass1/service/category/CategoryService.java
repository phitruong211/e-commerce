package ecommerce.ecommerce_ass1.service.category;

import ecommerce.ecommerce_ass1.model.dto.category.request.CategoryRequestDTO;
import ecommerce.ecommerce_ass1.model.dto.category.response.CategoryResponseDTO;
import ecommerce.ecommerce_ass1.model.entity.CategoryEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryService {

    CategoryResponseDTO insertCategory(CategoryRequestDTO category);
    CategoryResponseDTO updateCategory(UUID id, CategoryRequestDTO category);
    void deleteCategory(UUID id);

    CategoryEntity getCategoryByName(String name);
    CategoryEntity getCategoryById(UUID id);

    List<CategoryResponseDTO> getAllCategories();
    CategoryResponseDTO getCategoryResponseById(UUID id);
}
