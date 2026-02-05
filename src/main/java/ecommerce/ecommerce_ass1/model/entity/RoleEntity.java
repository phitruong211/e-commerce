package ecommerce.ecommerce_ass1.model.entity;

import ecommerce.ecommerce_ass1.infrastructure.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Entity
@Table(name = "role")
@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class RoleEntity extends BaseEntity {
    @Column(name = "role_name",  nullable = false, length = 255)
    private String roleName;

    @OneToMany(mappedBy = "role")
    private List<UserEntity> users;
}
