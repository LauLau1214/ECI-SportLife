package edu.eci.dosw.sportlife.controller.mapper;

import edu.eci.dosw.sportlife.controller.dto.UserResponse;
import edu.eci.dosw.sportlife.persistence.relational.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserResponseMapper {

    public UserResponse toResponse(UserEntity entity) {
        return UserResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .role(entity.getRole().name())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}