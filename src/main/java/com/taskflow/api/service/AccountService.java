package com.taskflow.api.service;

import java.nio.charset.StandardCharsets;

import com.taskflow.api.dto.RegisterRequestDTO;
import com.taskflow.api.dto.RegisterResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.model.Account;
import com.taskflow.api.repository.AccountRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accounts, PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    public RegisterResponseDTO register(RegisterRequestDTO request) {
        String password = request.password();
        if (password.getBytes(StandardCharsets.UTF_8).length > 72 || password.indexOf(0) >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña no es válida para BCrypt");
        }

        String username = request.username().strip();
        try {
            Account account = accounts.saveAndFlush(new Account(username, passwordEncoder.encode(password), request.role()));
            return new RegisterResponseDTO(account.getUsername(), account.getRole());
        } catch (DataIntegrityViolationException exception) {
            if (accounts.findByUsername(username).isPresent()) {
                throw new DuplicateResourceException("El nombre de usuario ya está registrado.", exception);
            }
            throw exception;
        }
    }
}
