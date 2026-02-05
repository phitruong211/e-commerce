package ecommerce.ecommerce_ass1.common.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(
        String code,
        String message,
        String error,
        String path,
        Instant timestamp,
        int status,
        Map<String, String> fieldErrors
) {
}
