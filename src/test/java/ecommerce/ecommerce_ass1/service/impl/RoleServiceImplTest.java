
        package ecommerce.ecommerce_ass1.service.impl;

import ecommerce.ecommerce_ass1.model.entity.RoleEntity;
import ecommerce.ecommerce_ass1.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    RoleRepository roleRepository;

    @InjectMocks
    RoleServiceImpl roleService;

    // ===================== createRole =====================

    @Test
    void createRole_success() {
        String roleName = "ADMIN";

        RoleEntity savedRole = RoleEntity.builder()
                .roleName(roleName)
                .build();

        when(roleRepository.save(any(RoleEntity.class)))
                .thenReturn(savedRole);

        RoleEntity result = roleService.createRole(roleName);

        assertNotNull(result);
        assertEquals(roleName, result.getRoleName());

        verify(roleRepository).save(any(RoleEntity.class));
    }

    // ===================== existsByRoleName =====================

    @Test
    void existsByRoleName_true() {
        when(roleRepository.existsByRoleName("ADMIN"))
                .thenReturn(true);

        boolean exists = roleService.existsByRoleName("ADMIN");

        assertTrue(exists);
        verify(roleRepository).existsByRoleName("ADMIN");
    }

    @Test
    void existsByRoleName_false() {
        when(roleRepository.existsByRoleName("GUEST"))
                .thenReturn(false);

        boolean exists = roleService.existsByRoleName("GUEST");

        assertFalse(exists);
        verify(roleRepository).existsByRoleName("GUEST");
    }
}