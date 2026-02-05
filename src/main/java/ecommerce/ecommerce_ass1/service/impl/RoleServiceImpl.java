package ecommerce.ecommerce_ass1.service.impl;

import ecommerce.ecommerce_ass1.model.entity.RoleEntity;
import ecommerce.ecommerce_ass1.repository.RoleRepository;
import ecommerce.ecommerce_ass1.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    public RoleEntity createRole(String roleName) {
        log.info("Creating role: {}", roleName);

        RoleEntity role = RoleEntity.builder()
                .roleName(roleName)
                .build();

        RoleEntity savedRole = roleRepository.save(role);
        log.info("Role created successfully: {}", roleName);

        return savedRole;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByRoleName(String roleName) {
        return roleRepository.existsByRoleName(roleName);
    }
}