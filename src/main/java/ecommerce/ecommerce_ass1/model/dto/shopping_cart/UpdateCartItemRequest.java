package ecommerce.ecommerce_ass1.model.dto.shopping_cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCartItemRequest {

    @NotNull(message = "Product ID is not null")
    private UUID productId;

    @NotNull(message = "Quantity is not null")
    @Min(value = 0, message = "Quantity is elqual or greater than zero")
    private Integer quantity;
}
