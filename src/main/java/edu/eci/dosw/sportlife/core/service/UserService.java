package edu.eci.dosw.sportlife.core.service;

import edu.eci.dosw.sportlife.controller.dto.*;
import edu.eci.dosw.sportlife.controller.mapper.UserResponseMapper;
import edu.eci.dosw.sportlife.core.exception.*;
import edu.eci.dosw.sportlife.core.security.JwtService;
import edu.eci.dosw.sportlife.core.validator.UserValidator;
import edu.eci.dosw.sportlife.persistence.relational.entity.UserEntity;
import edu.eci.dosw.sportlife.persistence.relational.mapper.UserMapper;
import edu.eci.dosw.sportlife.persistence.relational.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserResponseMapper userResponseMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserValidator userValidator;

    public UserResponse register(RegisterRequest request) {
        userValidator.validateEmailFormat(request.getEmail());
        userValidator.validateEmailNotExists(request.getEmail());
        userValidator.validatePassword(request.getPassword());

        UserEntity entity = userMapper.toEntity(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword())
        );

        return userResponseMapper.toResponse(userRepository.save(entity));
    }

    public LoginResponse login(LoginRequest request) {
        // Buscar usuario
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        // Validar contraseña
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        // Generar token
        String token = jwtService.generateToken(user);

        return LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .user(userResponseMapper.toResponse(user))
                .build();
    }

    public UserEntity findEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }
}