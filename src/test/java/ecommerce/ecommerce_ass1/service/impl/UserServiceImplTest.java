
package ecommerce.ecommerce_ass1.service.impl;

import ecommerce.ecommerce_ass1.mapper.UserMapper;
import ecommerce.ecommerce_ass1.model.dto.UserRequestDTO;
import ecommerce.ecommerce_ass1.model.entity.RoleEntity;
import ecommerce.ecommerce_ass1.model.entity.UserEntity;
import ecommerce.ecommerce_ass1.repository.RoleRepository;
import ecommerce.ecommerce_ass1.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    UserRepository userRepository;
    @Mock
    RoleRepository roleRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    UserMapper userMapper;

    @InjectMocks
    UserServiceImpl userService;

    UserRequestDTO request;
    UserEntity userEntity;
    RoleEntity role;

    @BeforeEach
    void setup() {
        request = new UserRequestDTO(
                "test@gmail.com",
                "123456",
                "0123456789",
                "Test",
                "User",
                LocalDate.of(2000, 1, 1),
                true);

        userEntity = new UserEntity();
        userEntity.setId(UUID.randomUUID());

        role = new RoleEntity();
        role.setId(UUID.randomUUID());
        role.setRoleName("GUEST");

        // MOCK CHUNG – SERVICE LUÔN DÙNG
        when(userMapper.to(any())).thenReturn(userEntity);
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(roleRepository.findByRoleName("GUEST"))
                .thenReturn(Optional.of(role));
    }

    @Test
    void register_success_saveUser() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhone(anyString())).thenReturn(false);

        String result = userService.register(request);

        assertEquals("", result);
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void register_emailExists_returnError() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        when(userRepository.existsByPhone(anyString())).thenReturn(false);

        String result = userService.register(request);

        assertTrue(result.contains("Email already exists"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_phoneExists_returnError() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhone(anyString())).thenReturn(true);

        String result = userService.register(request);

        assertTrue(result.contains("Phone already exists"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_roleNotExist_createRole() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByPhone(anyString())).thenReturn(false);

        when(roleRepository.findByRoleName("GUEST"))
                .thenReturn(Optional.empty());

        when(roleRepository.save(any()))
                .thenAnswer(i -> {
                    RoleEntity r = i.getArgument(0);
                    r.setId(UUID.randomUUID());
                    return r;
                });

        String result = userService.register(request);

        assertEquals("", result);
        verify(roleRepository).save(any(RoleEntity.class));
        verify(userRepository).save(any(UserEntity.class));
    }
}