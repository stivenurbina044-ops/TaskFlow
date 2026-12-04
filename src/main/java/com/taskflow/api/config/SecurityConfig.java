package com.taskflow.api.config;

import java.nio.charset.StandardCharsets;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.api.dto.ErrorResponseDTO;
import com.taskflow.api.model.Account;
import com.taskflow.api.model.AccountRole;
import com.taskflow.api.repository.AccountRepository;
import com.taskflow.api.security.JwtAuthenticationFilter;
import com.taskflow.api.security.JwtProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableConfigurationProperties(SecurityConfig.CorsProperties.class)
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtProvider jwtProvider,
            UserDetailsService accountDetails, ObjectMapper objectMapper,
            CorsConfigurationSource corsConfigurationSource) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/v1/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                        .permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, exception) -> {
                    response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
                    String message = authorization == null || authorization.isBlank()
                            ? "Envía un token JWT en el encabezado Authorization: Bearer <token>."
                            : "El token JWT es inválido o ha expirado.";
                    objectMapper.writeValue(response.getOutputStream(), new ErrorResponseDTO(
                            HttpStatus.UNAUTHORIZED.value(), "No autorizado", message, request.getRequestURI()));
                }))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new JwtAuthenticationFilter(jwtProvider, accountDetails), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(properties.allowedOrigins());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, "X-Requested-With"));
        configuration.setExposedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.LOCATION));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        configuration.validateAllowCredentials();

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @ConfigurationProperties("taskflow.security.cors")
    record CorsProperties(List<String> allowedOrigins) {}

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService accountDetails(AccountRepository accounts) {
        return username -> accounts.findByUsername(username)
                .map(account -> User.withUsername(account.getUsername())
                        .password(account.getPasswordHash())
                        .roles(account.getRole().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Cuenta no encontrada"));
    }

    @Bean
    AuthenticationManager authenticationManager(UserDetailsService accountDetails, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(accountDetails);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    ApplicationRunner createInitialAccount(AccountRepository accounts, PasswordEncoder passwordEncoder,
            @Value("${TASKFLOW_INITIAL_USERNAME:}") String username,
            @Value("${TASKFLOW_INITIAL_PASSWORD:}") String password) {
        return args -> {
            if (username.isEmpty() && password.isEmpty()) {
                return;
            }
            if (username.isBlank() || username.length() > 100 || password.isBlank()
                    || password.getBytes(StandardCharsets.UTF_8).length > 72 || password.indexOf(0) >= 0) {
                throw new IllegalArgumentException("Configura un usuario inicial y una contraseña BCrypt válida");
            }
            if (accounts.findByUsername(username).isEmpty()) {
                try {
                    accounts.saveAndFlush(new Account(username, passwordEncoder.encode(password), AccountRole.USER));
                } catch (DataIntegrityViolationException exception) {
                    if (accounts.findByUsername(username).isEmpty()) {
                        throw exception;
                    }
                }
            }
        };
    }
}
