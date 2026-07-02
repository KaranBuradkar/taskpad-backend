package com.taskpad.backend.service;

import com.taskpad.backend.entity.User;

public interface RefreshTokenService {
    String createRefreshToken(User user);
}
