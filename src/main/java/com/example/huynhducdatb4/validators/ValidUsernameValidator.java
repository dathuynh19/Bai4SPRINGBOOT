package com.example.huynhducdatb4.validators;

import com.example.huynhducdatb4.services.UserService;
import com.example.huynhducdatb4.validators.annotations.ValidUsername;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ValidUsernameValidator implements ConstraintValidator<ValidUsername, String> {
    @Autowired
    private UserService userService;

    @Override
    public boolean isValid(String username, ConstraintValidatorContext context) {
        if (username == null || username.isEmpty()) {
            return true; // null/empty handled by @NotBlank
        }
        if (userService == null) {
            return true; // Allow if service not initialized
        }
        return userService.findByUsername(username).isEmpty();
    }
}
