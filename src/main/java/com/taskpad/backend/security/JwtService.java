package com.taskpad.backend.security;

import com.taskpad.backend.config.JwtProperties;
import com.taskpad.backend.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private final JwtProperties jwtProperties;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtProperties.secretKey().getBytes(StandardCharsets.UTF_8));
    }

    public boolean isValid(String token) {
        try {
            getChaim(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims getChaim(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isExpired(String token) {
        Date expiry = getExpiry(token);
        return expiry.before(new Date());
    }

    public Date getExpiry(String token) {
        Claims chaim = getChaim(token);
        return chaim.getExpiration();
    }

    public String getUsername(String token) {
        try {
            Claims chaim = getChaim(token);
            return chaim.getSubject();
        } catch (Exception e) {
            log.warn(e.getMessage());
            throw e;
        }
    }

    private String generateToken(User user, Long expiration) {
        return Jwts.builder()
                .subject(user.getUsername())
                .signWith(getSecretKey())
                .claim("user_id", user.getId().toString())
                .claim("role", user.getAuthorities())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .compact();
    }

    public String generateAccessToken(User user) {
        return generateToken(user, jwtProperties.accessTokenExpiration());
    }

    public String generateRefreshToken(User user) {
        return generateToken(user, jwtProperties.refreshTokenExpiration());
    }
}
