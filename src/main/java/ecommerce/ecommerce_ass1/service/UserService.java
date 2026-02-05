package ecommerce.ecommerce_ass1.service;

import ecommerce.ecommerce_ass1.model.dto.UserRequestDTO;
import ecommerce.ecommerce_ass1.model.entity.RoleEntity;
import ecommerce.ecommerce_ass1.model.entity.UserEntity;

import java.time.LocalDate;

public interface UserService {
    String register(UserRequestDTO request);
}