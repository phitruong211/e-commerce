package ecommerce.ecommerce_ass1.model.dto.shopping_cart;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO implements Serializable {

    private List<CartItemDTO> items = new ArrayList<>();
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private Integer totalQuantity = 0;
    private Integer totalItems = 0;

    public void calculateTotals() {
        this.totalAmount = items.stream()
                .map(CartItemDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.totalQuantity = items.stream()
                .mapToInt(CartItemDTO::getQuantity)
                .sum();
        this.totalItems =  items.size();
    }
}
