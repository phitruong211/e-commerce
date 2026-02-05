package ecommerce.ecommerce_ass1.service.category;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.common.exception.ErrorCode;
import ecommerce.ecommerce_ass1.mapper.CategoryMapper;
import ecommerce.ecommerce_ass1.model.dto.category.request.CategoryRequestDTO;
import ecommerce.ecommerce_ass1.model.dto.category.response.CategoryResponseDTO;
import ecommerce.ecommerce_ass1.model.entity.CategoryEntity;
import ecommerce.ecommerce_ass1.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements  CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public CategoryResponseDTO insertCategory(CategoryRequestDTO category) {
        if (category == null) {
            throw new ApiException(ErrorCode.INVALID_REQUEST, "Category request must not be null");
        }
        String normalizedCategoryName = category.categoryName().trim().toLowerCase();

        if (categoryRepository.findByCategoryName(normalizedCategoryName).isPresent()) {
            throw new ApiException(ErrorCode.DUPLICATE_RESOURCE, "Category name already exists");
        }
        CategoryEntity categoryEntity = categoryMapper.toEntity(category);
        categoryRepository.save(categoryEntity);
        return categoryMapper.toResponse(categoryEntity);
    }

    @Transactional
    @Override
    public CategoryResponseDTO updateCategory(UUID id, CategoryRequestDTO category) {
        if (id == null || category == null) {
            throw new ApiException(ErrorCode.INVALID_REQUEST, "Category id and request must not be null");
        }
        String normalizedCategoryName = category.categoryName().trim().toLowerCase();
        CategoryEntity existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found"));
        if (!existingCategory.getCategoryName().equalsIgnoreCase(category.categoryName())) {
            if (categoryRepository.findByCategoryName(normalizedCategoryName).isPresent()) {
                throw new ApiException(ErrorCode.DUPLICATE_RESOURCE, "Category name already exists");
            }
        }
        categoryMapper.toUpdateEntity(category, existingCategory);
        categoryRepository.save(existingCategory);
        return categoryMapper.toResponse(existingCategory);
    }


    @Override
    public void deleteCategory(UUID id) {
        if (id == null){
            throw new ApiException(ErrorCode.INVALID_REQUEST, "Category id must not be null");
        }
        CategoryEntity existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found"));

        categoryRepository.delete(existingCategory);
    }

    @Override
    public CategoryEntity getCategoryByName(String name) {
        return categoryRepository.findByCategoryName(name).orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found"));
    }

    @Override
    public CategoryEntity getCategoryById(UUID id) {
        return categoryRepository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found"));
    }

    @Override
    public List<CategoryResponseDTO> getAllCategories() {
        List<CategoryEntity> list = categoryRepository.findAll();
        if (list.isEmpty()){
            throw  new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Category List not found");
        }
        List<CategoryResponseDTO> categoryResponseDTOList = new ArrayList<>();
        for (CategoryEntity categoryEntity : list){
            categoryResponseDTOList.add(categoryMapper.toResponse(categoryEntity));
        }
        return categoryResponseDTOList;
//        return list.stream().map(categoryMapper::toResponse).toList(); // Có thể dùng cách này cho ngắn gọn
    }

    @Override
    public CategoryResponseDTO getCategoryResponseById(UUID id) {
        if (id == null){
            throw new ApiException(ErrorCode.INVALID_REQUEST, "Category id must not be null");
        }
        CategoryEntity categoryEntity = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found"));
        return categoryMapper.toResponse(categoryEntity);
    }
}
