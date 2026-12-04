package com.taskflow.api.controller;

import java.nio.charset.StandardCharsets;

import com.taskflow.api.dto.AuthResponseDTO;
import com.taskflow.api.dto.LoginRequestDTO;
import com.taskflow.api.dto.RegisterRequestDTO;
import com.taskflow.api.dto.RegisterResponseDTO;
import com.taskflow.api.model.AccountRole;
import com.taskflow.api.security.JwtProvider;
import com.taskflow.api.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y emisión de tokens JWT")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final AccountService accountService;

    public AuthController(AuthenticationManager authenticationManager, JwtProvider jwtProvider,
            AccountService accountService) {
        this.authenticationManager = authenticationManager;
        this.jwtProvider = jwtProvider;
        this.accountService = accountService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una cuenta")
    @SecurityRequirements
    public RegisterResponseDTO register(@Valid @RequestBody RegisterRequestDTO request) {
        return accountService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida las credenciales y emite un token JWT.")
    @SecurityRequirements
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72 || request.password().indexOf(0) >= 0) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        Authentication authenticated = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        // The DAO provider loads exactly one account role through User.withUsername().roles(...).
        String authority = authenticated.getAuthorities().iterator().next().getAuthority();
        AccountRole role = AccountRole.valueOf(authority.substring("ROLE_".length()));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new AuthResponseDTO(jwtProvider.generateToken(authenticated.getName(), role)));
    }
}
