package ecommerce.ecommerce_ass1.mapper;

import ecommerce.ecommerce_ass1.model.dto.UserRequestDTO;
import ecommerce.ecommerce_ass1.model.entity.RoleEntity;
import ecommerce.ecommerce_ass1.model.entity.UserEntity;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.boot.security.autoconfigure.SecurityProperties.User;
import org.springframework.security.crypto.password.PasswordEncoder;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    UserEntity to(UserRequestDTO request);

}
