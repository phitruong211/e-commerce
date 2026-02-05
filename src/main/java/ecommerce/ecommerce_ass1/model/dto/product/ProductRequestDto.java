package ecommerce.ecommerce_ass1.model.dto.product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductRequestDto(
        String productName,
        String description,
        BigDecimal price,
        Long stockQuantity,
        UUID categoryId
) {
}
