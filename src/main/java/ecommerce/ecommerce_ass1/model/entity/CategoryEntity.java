package ecommerce.ecommerce_ass1.model.entity;

import ecommerce.ecommerce_ass1.infrastructure.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Entity
@Table(name = "category")
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryEntity extends BaseEntity {

    @Column(name = "category_name", nullable = false, length = 255)
    private String categoryName;

    @OneToMany(mappedBy = "category")
    private List<ProductEntity> productEntities;
}
