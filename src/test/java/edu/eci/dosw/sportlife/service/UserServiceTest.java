// test/service/UserServiceTest.java
package edu.eci.dosw.sportlife.service;

import edu.eci.dosw.sportlife.controller.dto.LoginRequest;
import edu.eci.dosw.sportlife.controller.dto.LoginResponse;
import edu.eci.dosw.sportlife.controller.dto.RegisterRequest;
import edu.eci.dosw.sportlife.controller.dto.UserResponse;
import edu.eci.dosw.sportlife.controller.mapper.UserResponseMapper;
import edu.eci.dosw.sportlife.core.exception.DuplicateEmailException;
import edu.eci.dosw.sportlife.core.exception.InvalidCredentialsException;
import edu.eci.dosw.sportlife.core.model.Role;
import edu.eci.dosw.sportlife.core.security.JwtService;
import edu.eci.dosw.sportlife.core.service.UserService;
import edu.eci.dosw.sportlife.core.validator.UserValidator;
import edu.eci.dosw.sportlife.persistence.relational.entity.UserEntity;
import edu.eci.dosw.sportlife.persistence.relational.mapper.UserMapper;
import edu.eci.dosw.sportlife.persistence.relational.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private UserMapper userMapper;
    @Mock private UserResponseMapper userResponseMapper;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private UserValidator userValidator;

    @InjectMocks
    private UserService userService;

    private UserEntity userEntity;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        userEntity = UserEntity.builder()
                .id(1L)
                .name("Juan Perez")
                .email("juan@test.com")
                .passwordHash("hashedPassword")
                .role(Role.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .name("Juan Perez")
                .email("juan@test.com")
                .role("CUSTOMER")
                .build();
    }

    // ── Register ──────────────────────────────────────

    @Test
    void register_withValidData_returnsUserResponse() {
        RegisterRequest request = new RegisterRequest("Juan Perez", "juan@test.com", "Password1");

        doNothing().when(userValidator).validateEmailFormat(any());
        doNothing().when(userValidator).validateEmailNotExists(any());
        doNothing().when(userValidator).validatePassword(any());
        when(userMapper.toEntity(any(), any(), any())).thenReturn(userEntity);
        when(passwordEncoder.encode(any())).thenReturn("hashedPassword");
        when(userRepository.save(any())).thenReturn(userEntity);
        when(userResponseMapper.toResponse(any())).thenReturn(userResponse);

        UserResponse result = userService.register(request);

        assertNotNull(result);
        assertEquals("juan@test.com", result.getEmail());
        assertEquals("Juan Perez", result.getName());
        verify(userRepository, times(1)).save(any());
    }

    @Test
    void register_whenEmailAlreadyExists_throwsDuplicateEmailException() {
        RegisterRequest request = new RegisterRequest("Juan Perez", "juan@test.com", "Password1");

        doThrow(new DuplicateEmailException("juan@test.com"))
                .when(userValidator).validateEmailNotExists("juan@test.com");

        assertThrows(DuplicateEmailException.class, () -> userService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_whenPasswordInvalid_throwsBusinessException() {
        RegisterRequest request = new RegisterRequest("Juan Perez", "juan@test.com", "weak");

        doNothing().when(userValidator).validateEmailFormat(any());
        doNothing().when(userValidator).validateEmailNotExists(any());
        doThrow(new edu.eci.dosw.sportlife.core.exception.BusinessException(
                "La contraseña debe tener mínimo 8 caracteres"))
                .when(userValidator).validatePassword("weak");

        assertThrows(edu.eci.dosw.sportlife.core.exception.BusinessException.class,
                () -> userService.register(request));
        verify(userRepository, never()).save(any());
    }

    // ── Login ─────────────────────────────────────────

    @Test
    void login_withValidCredentials_returnsLoginResponse() {
        LoginRequest request = new LoginRequest("juan@test.com", "Password1");

        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.matches("Password1", "hashedPassword")).thenReturn(true);
        when(jwtService.generateToken(userEntity)).thenReturn("jwt-token");
        when(userResponseMapper.toResponse(userEntity)).thenReturn(userResponse);

        LoginResponse result = userService.login(request);

        assertNotNull(result);
        assertEquals("jwt-token", result.getToken());
        assertEquals("Bearer", result.getType());
        assertNotNull(result.getUser());
    }

    @Test
    void login_whenEmailNotFound_throwsInvalidCredentialsException() {
        LoginRequest request = new LoginRequest("noexiste@test.com", "Password1");

        when(userRepository.findByEmail("noexiste@test.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> userService.login(request));
    }

    @Test
    void login_whenPasswordWrong_throwsInvalidCredentialsException() {
        LoginRequest request = new LoginRequest("juan@test.com", "WrongPass1");

        when(userRepository.findByEmail("juan@test.com")).thenReturn(Optional.of(userEntity));
        when(passwordEncoder.matches("WrongPass1", "hashedPassword")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> userService.login(request));
    }
}