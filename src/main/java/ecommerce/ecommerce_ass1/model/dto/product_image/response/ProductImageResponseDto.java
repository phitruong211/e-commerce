package ecommerce.ecommerce_ass1.model.dto.product_image.response;

import java.util.UUID;

public record ProductImageResponseDto(
        UUID id,
        String imageUrl,
        Boolean isPrimary,
        Integer displayOrder
) {
}
