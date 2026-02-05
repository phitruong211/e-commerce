package ecommerce.ecommerce_ass1.common.security;

import ecommerce.ecommerce_ass1.model.entity.UserEntity;
import ecommerce.ecommerce_ass1.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String phone) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByPhoneAndStatusTrue(phone)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String role = (user.getRole() != null && user.getRole().getRoleName() != null)
                ? user.getRole().getRoleName()
                : "GUEST";

        return new org.springframework.security.core.userdetails.User(
                user.getPhone(),
                user.getPassword(),
                user.isStatus(),
                true, true, true,
                List.of(new SimpleGrantedAuthority(role))
        );
    }
}
