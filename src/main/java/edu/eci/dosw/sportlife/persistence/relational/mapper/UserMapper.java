package edu.eci.dosw.sportlife.persistence.relational.mapper;

import edu.eci.dosw.sportlife.persistence.relational.entity.UserEntity;
import edu.eci.dosw.sportlife.core.model.Role;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserEntity toEntity(String name, String email, String passwordHash) {
        return UserEntity.builder()
                .name(name)
                .email(email)
                .passwordHash(passwordHash)
                .role(Role.CUSTOMER)
                .build();
    }
}