package ecommerce.ecommerce_ass1.model.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SortProductRequestDTO {
    private String searching;
    private UUID category;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String direction;
}
