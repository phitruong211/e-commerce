package ecommerce.ecommerce_ass1.model.dto.product;

import ecommerce.ecommerce_ass1.model.dto.product_image.response.ProductImageResponseDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductResponseDto(
        UUID id,
        String productName,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        String categoryName,
        UUID categoryId,
        List<ProductImageResponseDto> images
) {
}
