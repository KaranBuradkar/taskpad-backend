package com.taskpad.backend.service.impl;

import com.taskpad.backend.entity.RefreshToken;
import com.taskpad.backend.entity.User;
import com.taskpad.backend.repository.RefreshTokenRepository;
import com.taskpad.backend.security.JwtService;
import com.taskpad.backend.service.RefreshTokenService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository,
                                   JwtService jwtService) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public String createRefreshToken(User user) {

        String token = jwtService.generateRefreshToken(user);
        long expiry = jwtService.getExpiry(token).getTime();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(expiry);
        refreshToken.setRevoked(false);
        RefreshToken savedToken = refreshTokenRepository.save(refreshToken);
        return savedToken.getToken();
    }
}
