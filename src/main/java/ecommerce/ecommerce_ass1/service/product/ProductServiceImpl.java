package ecommerce.ecommerce_ass1.service.product;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.common.exception.ErrorCode;
import ecommerce.ecommerce_ass1.mapper.ProductMapper;
import ecommerce.ecommerce_ass1.model.dto.product.ProductRequestDto;
import ecommerce.ecommerce_ass1.model.dto.product.ProductResponseDto;
import ecommerce.ecommerce_ass1.model.dto.product.SortProductRequestDTO;
import ecommerce.ecommerce_ass1.model.entity.CategoryEntity;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import ecommerce.ecommerce_ass1.model.entity.ProductImageEntity;
import ecommerce.ecommerce_ass1.repository.CategoryRepository;
import ecommerce.ecommerce_ass1.repository.ProductRepository;
import ecommerce.ecommerce_ass1.service.category.CategoryService;
import ecommerce.ecommerce_ass1.service.s3.S3Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static ecommerce.ecommerce_ass1.repository.specification.ProductEntitySpecification.getSearchSpecification;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final ProductMapper  productMapper;
    private final CategoryRepository categoryRepository;
    private final S3Service s3Service;

    @Override
    public List<ProductResponseDto> findAll() {
        return productRepository.findAll()
                .stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    public ProductResponseDto findById(UUID id) {
        if(id == null) {
            throw new ApiException(
                    ErrorCode.INVALID_INPUT,
                    "Id must not be null");
        }
        ProductEntity product = productRepository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Product not found"));
        return productMapper.toResponse(product);
    }

    @Override
    public List<ProductResponseDto> findByName(String name) {
            if (name == null) {
                throw new ApiException(
                        ErrorCode.INVALID_INPUT,
                        "Id must not be null");
            }
            List<ProductEntity> product = productRepository.findAllByProductNameLike(name);
            return product.stream().map(productMapper::toResponse).toList();
    }

    @Override
    public List<ProductResponseDto> findByCategory(String category) {
            if (category == null) {
                throw new ApiException(
                        ErrorCode.INVALID_INPUT,
                        "Cate name must not be null");
            }
            List<ProductEntity> productEntities = productRepository.findAllByCategory_CategoryName(category);
            return productEntities.stream().map(productMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ProductResponseDto addProduct(ProductRequestDto product, List<MultipartFile> images) {
        log.info("🚀 Starting to add product: {}", product.productName());

        // 1. Validate input
        if (product == null) {
            throw new ApiException(ErrorCode.INVALID_INPUT, "Product dto must not be null");
        }
        if (product.categoryId() == null) {
            throw new ApiException(ErrorCode.INVALID_INPUT, "Category id must not be null");
        }

        // 2. Get category
        CategoryEntity cate = categoryService.getCategoryById(product.categoryId());
        if (cate == null) {
            throw new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found");
        }

        // 3. Map DTO -> Entity
        ProductEntity pd = productMapper.toEntity(product);
        if (pd == null) {
            throw new ApiException(ErrorCode.REQUEST_FAILED, "Cannot map product dto to entity");
        }
        pd.setCategory(cate);

        // 4. Save product TRƯỚC (để có ID)
        ProductEntity savedProduct = productRepository.save(pd);
        log.info("✅ Product saved with ID: {}", savedProduct.getId());

        // 5. Xử lý images (nếu có)
        if (images != null && !images.isEmpty()) {
            log.info("Processing {} images...", images.size());
            handleImageUpload(savedProduct, images);

            // Save lại để persist images
            savedProduct = productRepository.save(savedProduct);
            log.info("Product images saved successfully");
        }

        log.info("Product added successfully: {}", savedProduct.getId());
        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional
    public ProductResponseDto updateProduct(
            ProductRequestDto dto,
            UUID id,
            List<MultipartFile> newImages,
            List<UUID> deleteImageIds
    ) {
        log.info("🔄 Starting to update product: {}", id);

        // 1. Validate ID
        if (id == null) {
            throw new ApiException(ErrorCode.INVALID_INPUT, "Id must not be null");
        }

        // 2. Get existing product
        ProductEntity existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Product not found"));

        // 3. Update thông tin product (nếu có)
        if (dto != null) {
            // Update category nếu có
            if (dto.categoryId() != null) {
                CategoryEntity cate = categoryService.getCategoryById(dto.categoryId());
                if (cate == null) {
                    throw new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Category not found");
                }
                existingProduct.setCategory(cate);
            }

            // Update các field khác
            productMapper.toUpdateEntity(dto, existingProduct);
            log.debug("✅ Product info updated");
        }

        // 4. Xóa images cũ (nếu có)
        if (deleteImageIds != null && !deleteImageIds.isEmpty()) {
            log.info("🗑️  Deleting {} old images...", deleteImageIds.size());
            handleImageDeletion(existingProduct, deleteImageIds);
        }

        // 5. Thêm images mới (nếu có)
        if (newImages != null && !newImages.isEmpty()) {
            log.info("📸 Adding {} new images...", newImages.size());
            handleImageUpload(existingProduct, newImages);
        }

        // 6. Save và return
        ProductEntity updatedProduct = productRepository.save(existingProduct);
        log.info("✅ Product updated successfully: {}", id);

        return productMapper.toResponse(updatedProduct);
    }

    @Override
    @Transactional
    public boolean deleteProduct(UUID id) {
        log.info("🗑️  Starting to delete product: {}", id);

        if (id == null) {
            throw new ApiException(ErrorCode.INVALID_INPUT, "Id must not be null");
        }

        ProductEntity product = productRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Product not found"));

        // 1. Xóa tất cả images từ S3
        if (!product.getImages().isEmpty()) {
            List<String> imageUrls = product.getImages().stream()
                    .map(ProductImageEntity::getImageUrl)
                    .toList();

            try {
                s3Service.deleteMultipleFiles(imageUrls);
                log.info("✅ Deleted {} images from S3", imageUrls.size());
            } catch (Exception e) {
                log.error("❌ Error deleting images from S3 for product: {}", id, e);
                // Tiếp tục xóa product
            }
        }

        // 2. Xóa product (images sẽ tự động xóa do orphanRemoval = true)
        productRepository.delete(product);
        log.info("✅ Product deleted successfully: {}", id);

        return true;
    }


    /**
     * Upload images lên S3 và add vào product
     */
    private void handleImageUpload(ProductEntity product, List<MultipartFile> images) {
        try {
            // Validate images
            validateImages(images);

            // Upload lên S3
            List<String> imageUrls = s3Service.uploadMultipleFiles(images);
            log.info("✅ Uploaded {} images to S3", imageUrls.size());

            // Lấy displayOrder lớn nhất hiện tại
            int currentMaxOrder = product.getImages().stream()
                    .mapToInt(ProductImageEntity::getDisplayOrder)
                    .max()
                    .orElse(-1);

            // Tạo ProductImageEntity và add vào product
            for (int i = 0; i < imageUrls.size(); i++) {
                ProductImageEntity productImage = ProductImageEntity.builder()
                        .imageUrl(imageUrls.get(i))
                        .isPrimary(product.getImages().isEmpty() && i == 0)
                        .displayOrder(currentMaxOrder + i + 1)
                        .build();

                product.addImage(productImage);  // ← Dùng helper method
            }

            log.info("Added {} images to product", imageUrls.size());

        } catch (Exception e) {
            log.error("Error uploading images", e);
            throw new ApiException(
                    ErrorCode.REQUEST_FAILED,
                    "Failed to upload images: " + e.getMessage()
            );
        }
    }

    /**
     * Xóa images khỏi product và S3
     */
    private void handleImageDeletion(ProductEntity product, List<UUID> deleteImageIds) {
        List<ProductImageEntity> imagesToDelete = product.getImages().stream()
                .filter(img -> deleteImageIds.contains(img.getId()))
                .toList();

        for (ProductImageEntity image : imagesToDelete) {
            try {
                // Xóa từ S3
                s3Service.deleteFile(image.getImageUrl());

                // Xóa khỏi product (orphanRemoval sẽ xóa khỏi DB)
                product.removeImage(image);  // ← Dùng helper method

                log.debug("Deleted image: {}", image.getId());
            } catch (Exception e) {
                log.error("Failed to delete image {}: {}", image.getId(), e.getMessage());
                // Continue với images khác
            }
        }
    }

    /**
     * Validate images trước khi upload
     */
    private void validateImages(List<MultipartFile> images) {
        if (images == null || images.isEmpty()) {
            return;
        }

        // Giới hạn số lượng ảnh
        if (images.size() > 10) {
            throw new ApiException(ErrorCode.INVALID_INPUT, "Maximum 10 images allowed per product");
        }

        // Validate từng ảnh
        for (MultipartFile image : images) {
            // Check empty
            if (image.isEmpty()) {
                throw new ApiException(ErrorCode.INVALID_INPUT, "Image file is empty");
            }

            // Check file size (10MB)
            long maxSize = 10 * 1024 * 1024; // 10MB
            if (image.getSize() > maxSize) {
                throw new ApiException(
                        ErrorCode.INVALID_INPUT,
                        String.format("Image size must not exceed 10MB: %s (%.2f MB)",
                                image.getOriginalFilename(),
                                image.getSize() / (1024.0 * 1024.0))
                );
            }

            // Check file type
            String contentType = image.getContentType();
            List<String> allowedTypes = List.of("image/jpeg", "image/png", "image/jpg", "image/webp");

            if (contentType == null || !allowedTypes.contains(contentType)) {
                throw new ApiException(
                        ErrorCode.INVALID_INPUT,
                        String.format("Only JPEG, PNG, and WebP images are allowed: %s (type: %s)",
                                image.getOriginalFilename(),
                                contentType)
                );
            }
        }
    }



    @Override
    public List<ProductResponseDto> sortAndSearchProduct(SortProductRequestDTO sortRequest) {
        if(sortRequest == null) {
            throw new ApiException(ErrorCode.INVALID_INPUT, "SortRequest must not be null");
        }
        // nếu tất cả fields đều null thì dừng
        if(sortRequest.getSearching() == null &&
            sortRequest.getCategory() == null &&
            sortRequest.getMinPrice() == null &&
            sortRequest.getMaxPrice() == null &&
            sortRequest.getDirection() == null ) {
            throw new ApiException(ErrorCode.INVALID_INPUT, "All fields of SortRequest must not be null");

        }
        Specification<ProductEntity> sp = getSearchSpecification(sortRequest);

        List<ProductEntity> products = productRepository.findAll(sp);
        return products.stream()
                .map(productMapper::toResponse)
                .toList();
    }


    @Override
    public ProductEntity findEnityById(UUID id) {
        if(id == null) {
            throw new ApiException(
                    ErrorCode.INVALID_INPUT,
                    "Id must not be null");
        }
        return productRepository.findById(id).orElseThrow( () -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Product not found"));
    }

    @Override
    public boolean updateProductEntity(ProductEntity product) {
        ProductEntity pd = productRepository.findById(product.getId()).orElseThrow( () -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND, "Product not found"));
        productRepository.save(product);
        return true;
    }



}
