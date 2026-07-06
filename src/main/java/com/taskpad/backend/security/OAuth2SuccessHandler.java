package com.taskpad.backend.security;

import com.taskpad.backend.config.FrontendProperties;
import com.taskpad.backend.entity.AuthProvider;
import com.taskpad.backend.entity.Role;
import com.taskpad.backend.entity.User;
import com.taskpad.backend.repository.UserRepository;
import com.taskpad.backend.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    private final FrontendProperties frontendProperties;

    public OAuth2SuccessHandler(
            UserRepository userRepository,
            JwtService jwtService,
            RefreshTokenService refreshTokenService, FrontendProperties frontendProperties
    ) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.frontendProperties = frontendProperties;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2User oauthUser =
                (OAuth2User) authentication.getPrincipal();
        if (oauthUser == null) return;

        String email = oauthUser.getAttribute("email");

        String name = oauthUser.getAttribute("name");

        String picture = oauthUser.getAttribute("picture");

        String providerId = oauthUser.getAttribute("sub");

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {

                    User u = new User();

                    u.setEmail(email);
                    u.setFullName(name);
                    u.setProfilePicture(picture);

                    u.setProvider(AuthProvider.GOOGLE);

                    u.setProviderId(providerId);

                    u.setRole(Role.USER);

                    u.setEnabled(true);

                    u.setEmailVerified(true);

                    u.setLastLoginAt(System.currentTimeMillis());

                    return userRepository.save(u);
                });

        String refreshToken = refreshTokenService.createRefreshToken(user);

        String accessToken = jwtService.generateAccessToken(user);

        response.sendRedirect(
                frontendProperties.url() +
                        "/oauth2/success?token=" +
                        accessToken +
                        "&refreshToken=" +
                        refreshToken +
                        "&uId="+user.getId()
        );
    }
}