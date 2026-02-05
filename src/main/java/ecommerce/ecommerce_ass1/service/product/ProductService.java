package ecommerce.ecommerce_ass1.service.product;

import ecommerce.ecommerce_ass1.model.dto.product.ProductRequestDto;
import ecommerce.ecommerce_ass1.model.dto.product.ProductResponseDto;
import ecommerce.ecommerce_ass1.model.dto.product.SortProductRequestDTO;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ProductService {
     List<ProductResponseDto> findAll();
     ProductResponseDto findById(UUID id);
     List<ProductResponseDto> findByName(String name);
     List<ProductResponseDto> findByCategory(String category);


    ProductResponseDto  addProduct(ProductRequestDto product, List<MultipartFile> images);
    ProductResponseDto  updateProduct(ProductRequestDto product,
                           UUID id,
                           List<MultipartFile> newImages,
                           List<UUID> deleteImageIds);
    boolean deleteProduct(UUID id);


     List<ProductResponseDto> sortAndSearchProduct(SortProductRequestDTO sortRequest);
     ProductEntity findEnityById(UUID id);

     boolean updateProductEntity(ProductEntity  product);
    // Thêm thanh search
    // chỉnh sửa lại lọc theo cate gories và price max min và stock max min
    // tính năng search xong rồi lọc trong search đó luôn
}
