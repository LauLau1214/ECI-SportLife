package edu.eci.dosw.sportlife.controller.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginResponse {

    private String token;
    private String type = "Bearer";
    private UserResponse user;
}