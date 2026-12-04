package com.taskflow.api.security;

import java.security.Key;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import com.taskflow.api.model.AccountRole;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {
    private static final String ISSUER = "taskflow-api";

    private final Key key;
    private final long expirationMs;
    private final JwtParser parser;

    public JwtProvider(@Value("${taskflow.security.jwt.secret}") String secret,
            @Value("${taskflow.security.jwt.expiration-ms}") long expirationMs) {
        if (secret.isBlank()) {
            throw new IllegalArgumentException("Configura TASKFLOW_JWT_SECRET con una clave Base64");
        }
        if (expirationMs <= 0) {
            throw new IllegalArgumentException("La vigencia del JWT debe ser positiva");
        }
        this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        this.expirationMs = expirationMs;
        this.parser = Jwts.parserBuilder().setSigningKey(key).requireIssuer(ISSUER).build();
    }

    public String generateToken(String username, AccountRole role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setIssuer(ISSUER)
                .setSubject(username)
                .claim("role", role.name())
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusMillis(expirationMs)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        var claims = parser.parseClaimsJws(token).getBody();
        String username = claims.getSubject();
        if (claims.getExpiration() == null || username == null || username.isBlank()) {
            throw new JwtException("Al JWT le falta el usuario o la fecha de expiración");
        }
        return username;
    }

    public boolean validateToken(String token) {
        try {
            getUsernameFromToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }
}
