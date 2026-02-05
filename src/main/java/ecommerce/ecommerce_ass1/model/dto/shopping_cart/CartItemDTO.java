package ecommerce.ecommerce_ass1.model.dto.shopping_cart;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO implements Serializable {
    @NotNull(message = "Product ID is not null")
    private UUID productId;
    @NotNull(message = "Quantity is not null")
    @Min(value = 1, message = "Quantity must be greater than zero")
    private Integer quantity;

    private BigDecimal price;

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

}
