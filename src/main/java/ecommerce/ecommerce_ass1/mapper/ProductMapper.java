package ecommerce.ecommerce_ass1.mapper;

import ecommerce.ecommerce_ass1.model.dto.product.ProductRequestDto;
import ecommerce.ecommerce_ass1.model.dto.product.ProductResponseDto;
import ecommerce.ecommerce_ass1.model.dto.product_image.response.ProductImageResponseDto;
import ecommerce.ecommerce_ass1.model.entity.ProductEntity;
import ecommerce.ecommerce_ass1.model.entity.ProductImageEntity;
import org.mapstruct.*;

import java.util.List;

//map struct
@Mapper(// khai báo đây là một mapper, để thư viện tự sinh code mapper cho mình
        componentModel = "spring", // khai báo mapper thành Spring Bean để có thể dùng @autowired import trong class khác để sử dụng
        unmappedTargetPolicy = ReportingPolicy.IGNORE // nói mapper không báo lỗi các fields dto không dùng
)
public interface ProductMapper {

    //  ENTITY -> RESPONSE DTO
    //source: dữ liệu lấy từ
    //target: gán vào field nào
    @Mapping(source = "category.categoryName", target = "categoryName")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "images", target = "images")
    ProductResponseDto toResponse(ProductEntity entity);
    // nếu ví dụ có thêm cột category.id thì sao  --> @Mapping(source = "category.id", target = "categoryId")

    //  REQUEST DTO -> ENTITY --> Idea là từ cateId, lấy ra category entity gán vào product entity là xong
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "images", ignore = true)
    ProductEntity toEntity(ProductRequestDto dto);

    @Mapping(target = "category", ignore = true) // ignore ở đây có nghĩa là không gán giá trị cho field category, để service xử lý
    @Mapping(target = "images", ignore = true)
    void toUpdateEntity(ProductRequestDto dto, @MappingTarget ProductEntity entity);

    // ProductImageEntity → ProductImageResponseDto
    @Mapping(target = "id", source = "id")
    @Mapping(target = "imageUrl", source = "imageUrl")
    @Mapping(target = "isPrimary", source = "isPrimary")
    @Mapping(target = "displayOrder", source = "displayOrder")
    ProductImageResponseDto toImageResponse(ProductImageEntity entity);

    // List mapping
    List<ProductImageResponseDto> toImageResponses(List<ProductImageEntity> entities);



}
