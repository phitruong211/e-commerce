package ecommerce.ecommerce_ass1.service;

import ecommerce.ecommerce_ass1.model.entity.RoleEntity;

public interface RoleService {
    RoleEntity createRole(String roleName);
    boolean existsByRoleName(String roleName);
}