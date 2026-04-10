package edu.eci.dosw.sportlife.core.validator;

import edu.eci.dosw.sportlife.core.exception.BusinessException;
import edu.eci.dosw.sportlife.core.exception.DuplicateEmailException;
import edu.eci.dosw.sportlife.persistence.relational.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserValidator {

    private final UserRepository userRepository;

    // Valida que el email no esté registrado
    public void validateEmailNotExists(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
    }

    // Valida formato de email
    public void validateEmailFormat(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (email == null || !email.matches(emailRegex)) {
            throw new BusinessException("El formato del correo no es válido");
        }
    }

    // Valida que la contraseña cumpla requisitos mínimos
    public void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new BusinessException(
                    "La contraseña debe tener mínimo 8 caracteres");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new BusinessException(
                    "La contraseña debe tener al menos una mayúscula");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new BusinessException(
                    "La contraseña debe tener al menos un número");
        }
    }
}