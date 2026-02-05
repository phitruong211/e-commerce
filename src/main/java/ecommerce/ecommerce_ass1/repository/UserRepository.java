package ecommerce.ecommerce_ass1.repository;

import ecommerce.ecommerce_ass1.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByPhoneAndStatusTrue(String phone);

    // Dùng cho login
    Optional<UserEntity> findByEmail(String email);

    // Dùng cho register - check trùng email
    boolean existsByEmail(String email);

    // Dùng cho register - check trùng phone
    boolean existsByPhone(String phone);
}
