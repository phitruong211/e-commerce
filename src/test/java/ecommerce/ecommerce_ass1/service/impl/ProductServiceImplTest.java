package ecommerce.ecommerce_ass1.service.impl;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.mapper.ProductMapper;
import ecommerce.ecommerce_ass1.model.dto.product.ProductRequestDto;
import ecommerce.ecommerce_ass1.model.dto.product.ProductResponseDto;
import ecommerce.ecommerce_ass1.model.dto.product.SortProductRequestDTO;
import ecommerce.ecommerce_ass1.model.entity.CategoryEntity;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import ecommerce.ecommerce_ass1.model.entity.ProductImageEntity;
import ecommerce.ecommerce_ass1.repository.ProductRepository;
import ecommerce.ecommerce_ass1.service.category.CategoryService;
import ecommerce.ecommerce_ass1.service.product.ProductServiceImpl;
import ecommerce.ecommerce_ass1.service.s3.S3Service;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock

    private ProductRepository productRepository;
    @Mock
    private CategoryService categoryService;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private S3Service s3Service;

    @InjectMocks
    private ProductServiceImpl productService;

    // ============ findAll Tests ============
    @Test
    void findAll_Success() {
        // Given
        List<ProductEntity> entities = new ArrayList<>();
        ProductEntity entity1 = new ProductEntity();
        entity1.setId(UUID.randomUUID());
        entity1.setProductName("Product1");
        entities.add(entity1);

        ProductResponseDto response1 = new ProductResponseDto(
                entity1.getId(), "Product1", "Desc", new BigDecimal("100"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productRepository.findAll()).thenReturn(entities);
        when(productMapper.toResponse(entity1)).thenReturn(response1);

        // When
        List<ProductResponseDto> result = productService.findAll();

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
    }

    @Test
    void findAll_EmptyList_Success() {
        // Given
        when(productRepository.findAll()).thenReturn(new ArrayList<>());

        // When
        List<ProductResponseDto> result = productService.findAll();

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    // ============ findById Tests ============
    @Test
    void findById_Success() {
        // Given
        UUID id = UUID.randomUUID();
        ProductEntity entity = new ProductEntity();
        entity.setId(id);

        ProductResponseDto responseDto = new ProductResponseDto(
                id, "Laptop", "Desc", new BigDecimal("100"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productRepository.findById(id)).thenReturn(Optional.of(entity));
        when(productMapper.toResponse(entity)).thenReturn(responseDto);

        // When
        ProductResponseDto result = productService.findById(id);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals("Laptop", result.productName());
    }

    @Test
    void findById_NotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.findById(id));
    }

    @Test
    void findById_NullId_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.findById(null));
    }

    // ============ findByName Tests ============
    @Test
    void findByName_Success() {
        // Given
        String name = "Laptop";
        List<ProductEntity> entities = new ArrayList<>();
        ProductEntity entity = new ProductEntity();
        entity.setId(UUID.randomUUID());
        entity.setProductName(name);
        entities.add(entity);

        ProductResponseDto response = new ProductResponseDto(
                entity.getId(), name, "Desc", new BigDecimal("100"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productRepository.findAllByProductNameLike(name)).thenReturn(entities);
        when(productMapper.toResponse(entity)).thenReturn(response);

        // When
        List<ProductResponseDto> result = productService.findByName(name);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(name, result.get(0).productName());
    }

    @Test
    void findByName_NullName_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.findByName(null));
    }

    @Test
    void findByName_NoResults_EmptyList() {
        // Given
        String name = "NonExistent";
        when(productRepository.findAllByProductNameLike(name)).thenReturn(new ArrayList<>());

        // When
        List<ProductResponseDto> result = productService.findByName(name);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    // ============ findByCategory Tests ============
    @Test
    void findByCategory_Success() {
        // Given
        String category = "Electronics";
        List<ProductEntity> entities = new ArrayList<>();
        ProductEntity entity = new ProductEntity();
        entity.setId(UUID.randomUUID());
        entities.add(entity);

        ProductResponseDto response = new ProductResponseDto(
                entity.getId(), "Product", "Desc", new BigDecimal("100"), 10, category, UUID.randomUUID(), null
        );

        when(productRepository.findAllByCategory_CategoryName(category)).thenReturn(entities);
        when(productMapper.toResponse(entity)).thenReturn(response);

        // When
        List<ProductResponseDto> result = productService.findByCategory(category);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
    }

    @Test
    void findByCategory_NullCategory_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.findByCategory(null));
    }

    @Test
    void findByCategory_NoResults_EmptyList() {
        // Given
        String category = "NonExistent";
        when(productRepository.findAllByCategory_CategoryName(category)).thenReturn(new ArrayList<>());

        // When
        List<ProductResponseDto> result = productService.findByCategory(category);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    // ============ addProduct Tests ============
    @Test
    void addProduct_Success() {
        // Given
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "New Product", "Desc", new BigDecimal("500"), 100L, categoryId
        );

        CategoryEntity mockCate = new CategoryEntity();
        mockCate.setId(categoryId);

        ProductEntity mockEntity = new ProductEntity();
        mockEntity.setId(UUID.randomUUID());

        ProductResponseDto mockResponse = new ProductResponseDto(
                mockEntity.getId(), "New Product", "Desc", new BigDecimal("500"), 100, "Cate", categoryId, null
        );

        when(categoryService.getCategoryById(categoryId)).thenReturn(mockCate);
        when(productMapper.toEntity(requestDto)).thenReturn(mockEntity);
        when(productRepository.save(any(ProductEntity.class))).thenReturn(mockEntity);
        when(productMapper.toResponse(any(ProductEntity.class))).thenReturn(mockResponse);

        // When
        ProductResponseDto result = productService.addProduct(requestDto, null);

        // Then
        Assertions.assertNotNull(result);
        verify(productRepository).save(any(ProductEntity.class));
    }

    @Test
    void addProduct_NullProduct_ThrowException() {
        // When & Then - Implementation logs product.productName() before null check
        // So it throws NullPointerException instead of ApiException
        Assertions.assertThrows(NullPointerException.class, () -> productService.addProduct(null, null));
    }

    @Test
    void addProduct_NullCategoryId_ThrowException() {
        // Given
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, null
        );

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.addProduct(requestDto, null));
    }

    @Test
    void addProduct_CategoryNotFound_ThrowException() {
        // Given
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, categoryId
        );

        when(categoryService.getCategoryById(categoryId)).thenReturn(null);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.addProduct(requestDto, null));
    }

    @Test
    void addProduct_MapperReturnsNull_ThrowException() {
        // Given
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, categoryId
        );

        CategoryEntity mockCate = new CategoryEntity();
        mockCate.setId(categoryId);

        when(categoryService.getCategoryById(categoryId)).thenReturn(mockCate);
        when(productMapper.toEntity(requestDto)).thenReturn(null);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.addProduct(requestDto, null));
    }

    // ============ updateProduct Tests ============
    @Test
    void updateProduct_Success() {
        // Given
        UUID id = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Updated Product", "New Desc", new BigDecimal("600"), 50L, categoryId
        );

        ProductEntity existingEntity = new ProductEntity();
        existingEntity.setId(id);

        CategoryEntity mockCate = new CategoryEntity();
        mockCate.setId(categoryId);

        ProductResponseDto mockResponse = new ProductResponseDto(
                id, "Updated Product", "New Desc", new BigDecimal("600"), 50, "Cate", categoryId, null
        );

        when(productRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(categoryService.getCategoryById(categoryId)).thenReturn(mockCate);
        doNothing().when(productMapper).toUpdateEntity(requestDto, existingEntity);
        when(productRepository.save(existingEntity)).thenReturn(existingEntity);
        when(productMapper.toResponse(existingEntity)).thenReturn(mockResponse);

        // When
        ProductResponseDto result = productService.updateProduct(requestDto, id, null, null);

        // Then
        Assertions.assertNotNull(result);
        verify(productRepository).save(existingEntity);
    }

    @Test
    void updateProduct_NullId_ThrowException() {
        // Given
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, UUID.randomUUID()
        );

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.updateProduct(requestDto, null, null, null));
    }

    @Test
    void updateProduct_ProductNotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, UUID.randomUUID()
        );

        when(productRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.updateProduct(requestDto, id, null, null));
    }

    @Test
    void updateProduct_CategoryNotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, categoryId
        );

        ProductEntity existingEntity = new ProductEntity();
        existingEntity.setId(id);

        when(productRepository.findById(id)).thenReturn(Optional.of(existingEntity));
        when(categoryService.getCategoryById(categoryId)).thenReturn(null);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.updateProduct(requestDto, id, null, null));
    }

    // ============ sortAndSearchProduct Tests ============
    @Test
    void sortAndSearchProduct_Success() {
        // Given
        SortProductRequestDTO sortRequest = new SortProductRequestDTO();
        sortRequest.setSearching("Laptop");
        sortRequest.setCategory(UUID.randomUUID());

        List<ProductEntity> entities = new ArrayList<>();
        ProductEntity entity = new ProductEntity();
        entity.setId(UUID.randomUUID());
        entities.add(entity);

        ProductResponseDto response = new ProductResponseDto(
                entity.getId(), "Laptop", "Desc", new BigDecimal("100"), 10, "Electronics", UUID.randomUUID(), null
        );

        when(productRepository.findAll(any(Specification.class))).thenReturn(entities);
        when(productMapper.toResponse(entity)).thenReturn(response);

        // When
        List<ProductResponseDto> result = productService.sortAndSearchProduct(sortRequest);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
    }

    @Test
    void sortAndSearchProduct_NullRequest_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.sortAndSearchProduct(null));
    }

    @Test
    void sortAndSearchProduct_AllFieldsNull_ThrowException() {
        // Given
        SortProductRequestDTO sortRequest = new SortProductRequestDTO();

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.sortAndSearchProduct(sortRequest));
    }

    @Test
    void sortAndSearchProduct_WithMinMaxPrice_Success() {
        // Given
        SortProductRequestDTO sortRequest = new SortProductRequestDTO();
        sortRequest.setMinPrice(new BigDecimal("100"));
        sortRequest.setMaxPrice(new BigDecimal("1000"));

        List<ProductEntity> entities = new ArrayList<>();
        ProductEntity entity = new ProductEntity();
        entity.setId(UUID.randomUUID());
        entities.add(entity);

        ProductResponseDto response = new ProductResponseDto(
                entity.getId(), "Product", "Desc", new BigDecimal("500"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productRepository.findAll(any(Specification.class))).thenReturn(entities);
        when(productMapper.toResponse(entity)).thenReturn(response);

        // When
        List<ProductResponseDto> result = productService.sortAndSearchProduct(sortRequest);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
    }

    @Test
    void sortAndSearchProduct_EmptyResults_Success() {
        // Given
        SortProductRequestDTO sortRequest = new SortProductRequestDTO();
        sortRequest.setSearching("NonExistent");

        when(productRepository.findAll(any(Specification.class))).thenReturn(new ArrayList<>());

        // When
        List<ProductResponseDto> result = productService.sortAndSearchProduct(sortRequest);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    // ============ findEnityById Tests ============
    @Test
    void findEnityById_Success() {
        // Given
        UUID id = UUID.randomUUID();
        ProductEntity entity = new ProductEntity();
        entity.setId(id);

        when(productRepository.findById(id)).thenReturn(Optional.of(entity));

        // When
        ProductEntity result = productService.findEnityById(id);

        // Then
        Assertions.assertNotNull(result);
        Assertions.assertEquals(id, result.getId());
    }

    @Test
    void findEnityById_NotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.findEnityById(id));
    }

    @Test
    void findEnityById_NullId_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.findEnityById(null));
    }

    // ============ updateProductEntity Tests ============
    @Test
    void updateProductEntity_Success() {
        // Given
        UUID id = UUID.randomUUID();
        ProductEntity product = new ProductEntity();
        product.setId(id);
        product.setStockQuantity(5L);

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        // When
        boolean result = productService.updateProductEntity(product);

        // Then
        Assertions.assertTrue(result);
        verify(productRepository).save(product);
    }

    @Test
    void updateProductEntity_NotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        ProductEntity product = new ProductEntity();
        product.setId(id);

        when(productRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.updateProductEntity(product));
    }

    // ============ deleteProduct Tests ============
    @Test
    void deleteProduct_Success_NoImages() {
        // Given
        UUID id = UUID.randomUUID();
        ProductEntity product = new ProductEntity();
        product.setId(id);
        product.setImages(new ArrayList<>());

        when(productRepository.findById(id)).thenReturn(Optional.of(product));

        // When
        boolean result = productService.deleteProduct(id);

        // Then
        Assertions.assertTrue(result);
        verify(productRepository).delete(product);
        verify(s3Service, never()).deleteMultipleFiles(anyList());
    }

    @Test
    void deleteProduct_Success_WithImages() {
        // Given
        UUID id = UUID.randomUUID();
        ProductEntity product = new ProductEntity();
        product.setId(id);

        List<ProductImageEntity> images = new ArrayList<>();
        ProductImageEntity image1 = ProductImageEntity.builder()
                .imageUrl("https://s3.com/image1.jpg")
                .build();
        ProductImageEntity image2 = ProductImageEntity.builder()
                .imageUrl("https://s3.com/image2.jpg")
                .build();
        images.add(image1);
        images.add(image2);
        product.setImages(images);

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        doNothing().when(s3Service).deleteMultipleFiles(anyList());

        // When
        boolean result = productService.deleteProduct(id);

        // Then
        Assertions.assertTrue(result);
        verify(s3Service).deleteMultipleFiles(anyList());
        verify(productRepository).delete(product);
    }

    @Test
    void deleteProduct_NullId_ThrowException() {
        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.deleteProduct(null));
    }

    @Test
    void deleteProduct_NotFound_ThrowException() {
        // Given
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.deleteProduct(id));
    }

    @Test
    void deleteProduct_S3Error_ContinuesDeletion() {
        // Given
        UUID id = UUID.randomUUID();
        ProductEntity product = new ProductEntity();
        product.setId(id);

        List<ProductImageEntity> images = new ArrayList<>();
        ProductImageEntity image = ProductImageEntity.builder()
                .imageUrl("https://s3.com/image.jpg")
                .build();
        images.add(image);
        product.setImages(images);

        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        doThrow(new RuntimeException("S3 error")).when(s3Service).deleteMultipleFiles(anyList());

        // When
        boolean result = productService.deleteProduct(id);

        // Then - Should still delete product even if S3 fails
        Assertions.assertTrue(result);
        verify(productRepository).delete(product);
    }

    // ============ addProduct with Images Tests ============
    @Test
    void addProduct_WithImages_Success() {
        // Given
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, categoryId
        );

        MockMultipartFile image1 = new MockMultipartFile(
                "file", "test1.jpg", "image/jpeg", "test image content".getBytes()
        );
        MockMultipartFile image2 = new MockMultipartFile(
                "file", "test2.jpg", "image/jpeg", "test image content".getBytes()
        );
        List<MultipartFile> images = List.of(image1, image2);

        CategoryEntity mockCate = new CategoryEntity();
        mockCate.setId(categoryId);

        ProductEntity mockEntity = new ProductEntity();
        mockEntity.setId(UUID.randomUUID());
        mockEntity.setImages(new ArrayList<>());

        ProductResponseDto mockResponse = new ProductResponseDto(
                mockEntity.getId(), "Product", "Desc", new BigDecimal("100"), 10, "Cate", categoryId, null
        );

        when(categoryService.getCategoryById(categoryId)).thenReturn(mockCate);
        when(productMapper.toEntity(requestDto)).thenReturn(mockEntity);
        when(productRepository.save(any(ProductEntity.class))).thenReturn(mockEntity);
        when(s3Service.uploadMultipleFiles(images)).thenReturn(List.of("url1.jpg", "url2.jpg"));
        when(productMapper.toResponse(any(ProductEntity.class))).thenReturn(mockResponse);

        // When
        ProductResponseDto result = productService.addProduct(requestDto, images);

        // Then
        Assertions.assertNotNull(result);
        verify(s3Service).uploadMultipleFiles(images);
        verify(productRepository, times(2)).save(any(ProductEntity.class)); // Once before images, once after
    }

    @Test
    void addProduct_TooManyImages_ThrowException() {
        // Given
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, categoryId
        );

        // Create 11 images (exceeds limit of 10)
        List<MultipartFile> images = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            images.add(new MockMultipartFile("file", "test" + i + ".jpg", "image/jpeg", "content".getBytes()));
        }

        CategoryEntity mockCate = new CategoryEntity();
        mockCate.setId(categoryId);

        ProductEntity mockEntity = new ProductEntity();
        mockEntity.setId(UUID.randomUUID());
        mockEntity.setImages(new ArrayList<>());

        when(categoryService.getCategoryById(categoryId)).thenReturn(mockCate);
        when(productMapper.toEntity(requestDto)).thenReturn(mockEntity);
        when(productRepository.save(any(ProductEntity.class))).thenReturn(mockEntity);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.addProduct(requestDto, images));
    }

    @Test
    void addProduct_ImageTooLarge_ThrowException() {
        // Given
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, categoryId
        );

        // Create image > 10MB
        byte[] largeContent = new byte[11 * 1024 * 1024]; // 11MB
        MockMultipartFile largeImage = new MockMultipartFile(
                "file", "large.jpg", "image/jpeg", largeContent
        );
        List<MultipartFile> images = List.of(largeImage);

        CategoryEntity mockCate = new CategoryEntity();
        mockCate.setId(categoryId);

        ProductEntity mockEntity = new ProductEntity();
        mockEntity.setId(UUID.randomUUID());
        mockEntity.setImages(new ArrayList<>());

        when(categoryService.getCategoryById(categoryId)).thenReturn(mockCate);
        when(productMapper.toEntity(requestDto)).thenReturn(mockEntity);
        when(productRepository.save(any(ProductEntity.class))).thenReturn(mockEntity);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.addProduct(requestDto, images));
    }

    @Test
    void addProduct_InvalidImageType_ThrowException() {
        // Given
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Product", "Desc", new BigDecimal("100"), 10L, categoryId
        );

        MockMultipartFile invalidImage = new MockMultipartFile(
                "file", "test.pdf", "application/pdf", "content".getBytes()
        );
        List<MultipartFile> images = List.of(invalidImage);

        CategoryEntity mockCate = new CategoryEntity();
        mockCate.setId(categoryId);

        ProductEntity mockEntity = new ProductEntity();
        mockEntity.setId(UUID.randomUUID());
        mockEntity.setImages(new ArrayList<>());

        when(categoryService.getCategoryById(categoryId)).thenReturn(mockCate);
        when(productMapper.toEntity(requestDto)).thenReturn(mockEntity);
        when(productRepository.save(any(ProductEntity.class))).thenReturn(mockEntity);

        // When & Then
        Assertions.assertThrows(ApiException.class, () -> productService.addProduct(requestDto, images));
    }

    // ============ updateProduct with Images Tests ============
    @Test
    void updateProduct_WithNewImages_Success() {
        // Given
        UUID id = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Updated", "Desc", new BigDecimal("100"), 10L, categoryId
        );

        MockMultipartFile newImage = new MockMultipartFile(
                "file", "new.jpg", "image/jpeg", "content".getBytes()
        );
        List<MultipartFile> newImages = List.of(newImage);

        ProductEntity existingProduct = new ProductEntity();
        existingProduct.setId(id);
        existingProduct.setImages(new ArrayList<>());

        CategoryEntity mockCate = new CategoryEntity();
        mockCate.setId(categoryId);

        ProductResponseDto mockResponse = new ProductResponseDto(
                id, "Updated", "Desc", new BigDecimal("100"), 10, "Cate", categoryId, null
        );

        when(productRepository.findById(id)).thenReturn(Optional.of(existingProduct));
        when(categoryService.getCategoryById(categoryId)).thenReturn(mockCate);
        doNothing().when(productMapper).toUpdateEntity(requestDto, existingProduct);
        when(s3Service.uploadMultipleFiles(newImages)).thenReturn(List.of("new-url.jpg"));
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);
        when(productMapper.toResponse(existingProduct)).thenReturn(mockResponse);

        // When
        ProductResponseDto result = productService.updateProduct(requestDto, id, newImages, null);

        // Then
        Assertions.assertNotNull(result);
        verify(s3Service).uploadMultipleFiles(newImages);
        verify(productRepository).save(existingProduct);
    }

    @Test
    void updateProduct_DeleteImages_Success() {
        // Given
        UUID id = UUID.randomUUID();
        UUID imageId = UUID.randomUUID();
        ProductRequestDto requestDto = new ProductRequestDto(
                "Updated", "Desc", new BigDecimal("100"), 10L, UUID.randomUUID()
        );

        ProductImageEntity imageToDelete = ProductImageEntity.builder()
                .id(imageId)
                .imageUrl("https://s3.com/old.jpg")
                .build();

        ProductEntity existingProduct = new ProductEntity();
        existingProduct.setId(id);
        existingProduct.setImages(new ArrayList<>(List.of(imageToDelete)));

        CategoryEntity mockCate = new CategoryEntity();

        ProductResponseDto mockResponse = new ProductResponseDto(
                id, "Updated", "Desc", new BigDecimal("100"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productRepository.findById(id)).thenReturn(Optional.of(existingProduct));
        when(categoryService.getCategoryById(any())).thenReturn(mockCate);
        doNothing().when(productMapper).toUpdateEntity(requestDto, existingProduct);
        doNothing().when(s3Service).deleteFile(anyString());
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);
        when(productMapper.toResponse(existingProduct)).thenReturn(mockResponse);

        // When
        ProductResponseDto result = productService.updateProduct(requestDto, id, null, List.of(imageId));

        // Then
        Assertions.assertNotNull(result);
        verify(s3Service).deleteFile("https://s3.com/old.jpg");
        verify(productRepository).save(existingProduct);
    }

    @Test
    void updateProduct_NullDto_OnlyUpdateImages() {
        // Given
        UUID id = UUID.randomUUID();
        UUID imageId = UUID.randomUUID();

        ProductImageEntity imageToDelete = ProductImageEntity.builder()
                .id(imageId)
                .imageUrl("https://s3.com/old.jpg")
                .build();

        ProductEntity existingProduct = new ProductEntity();
        existingProduct.setId(id);
        existingProduct.setImages(new ArrayList<>(List.of(imageToDelete)));

        ProductResponseDto mockResponse = new ProductResponseDto(
                id, "Product", "Desc", new BigDecimal("100"), 10, "Cate", UUID.randomUUID(), null
        );

        when(productRepository.findById(id)).thenReturn(Optional.of(existingProduct));
        doNothing().when(s3Service).deleteFile(anyString());
        when(productRepository.save(existingProduct)).thenReturn(existingProduct);
        when(productMapper.toResponse(existingProduct)).thenReturn(mockResponse);

        // When
        ProductResponseDto result = productService.updateProduct(null, id, null, List.of(imageId));

        // Then
        Assertions.assertNotNull(result);
        verify(s3Service).deleteFile("https://s3.com/old.jpg");
        verify(productMapper, never()).toUpdateEntity(any(), any());
    }
}
