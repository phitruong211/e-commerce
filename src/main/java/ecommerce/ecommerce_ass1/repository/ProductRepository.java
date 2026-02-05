package ecommerce.ecommerce_ass1.repository;

import ecommerce.ecommerce_ass1.model.entity.CategoryEntity;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, UUID>, JpaSpecificationExecutor<ProductEntity> {
    List<ProductEntity> findAllByProductNameLike(String productName);

    List<ProductEntity> findAllByCategory(CategoryEntity category);

    List<ProductEntity> findAllByCategory_CategoryName(String categoryCategoryName);
}
