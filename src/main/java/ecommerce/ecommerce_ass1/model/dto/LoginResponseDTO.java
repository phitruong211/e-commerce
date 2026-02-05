package ecommerce.ecommerce_ass1.model.dto;

import java.util.UUID;

public record LoginResponseDTO(
        String accessToken,
        String refreshToken,
        Long expiresIn
) {}

