package ecommerce.ecommerce_ass1.repository;

import ecommerce.ecommerce_ass1.model.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository  extends JpaRepository<RoleEntity, UUID> {
    boolean existsByRoleName(String roleName);
    Optional<RoleEntity> findByRoleName(String roleName);
}
