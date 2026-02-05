package ecommerce.ecommerce_ass1.model.dto.category.response;

import java.util.UUID;

public record CategoryResponseDTO(
        UUID id,
        String categoryName
) {
}
