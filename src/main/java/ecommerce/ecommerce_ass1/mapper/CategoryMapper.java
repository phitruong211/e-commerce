package ecommerce.ecommerce_ass1.mapper;

import ecommerce.ecommerce_ass1.model.dto.category.request.CategoryRequestDTO;
import ecommerce.ecommerce_ass1.model.dto.category.response.CategoryResponseDTO;
import ecommerce.ecommerce_ass1.model.entity.CategoryEntity;
import ecommerce.ecommerce_ass1.model.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface CategoryMapper {

    CategoryResponseDTO toResponse(CategoryEntity category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CategoryEntity toEntity(CategoryRequestDTO category);

    CategoryEntity toUpdateEntity(CategoryRequestDTO category, @MappingTarget CategoryEntity categoryEntity);
}
