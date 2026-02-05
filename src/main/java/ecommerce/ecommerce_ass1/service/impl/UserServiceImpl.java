package ecommerce.ecommerce_ass1.service.impl;

import ecommerce.ecommerce_ass1.mapper.UserMapper;
import ecommerce.ecommerce_ass1.model.dto.UserRequestDTO;
import ecommerce.ecommerce_ass1.model.entity.RoleEntity;
import ecommerce.ecommerce_ass1.model.entity.UserEntity;
import ecommerce.ecommerce_ass1.repository.RoleRepository;
import ecommerce.ecommerce_ass1.repository.UserRepository;
import ecommerce.ecommerce_ass1.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public String register(UserRequestDTO request) {
        String result = "";
        // 1. Validate unique
        if (userRepository.existsByEmail(request.email())) {
            result += "Email already exists \n";

        }

        if (userRepository.existsByPhone(request.phone())) {
            result += "Phone already exists";
        }

        // 2. Lấy hoặc tạo ROLE_ADMIN
        RoleEntity role = roleRepository.findByRoleName("GUEST")
                .orElseGet(() -> {
                    RoleEntity r = new RoleEntity();
                    r.setRoleName("GUEST");
                    return roleRepository.save(r);
                });

        // 3. Map DTO → Entity
        UserEntity user = userMapper.to(request);
        user.setStatus(true);
        // 4. Xử lý logic đặc biệt
        user.setPassword(passwordEncoder.encode(request.password()));

        user.setRole(role);

        // 5. Persist
        if (result.isEmpty()) {
            userRepository.save(user);
        }
        return result;
    }
}