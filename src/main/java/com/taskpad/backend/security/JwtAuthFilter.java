package com.taskpad.backend.security;

import com.taskpad.backend.entity.User;
import com.taskpad.backend.exception.UserNotFoundException;
import com.taskpad.backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Autowired
    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            log.debug("incoming request: {} {}", request.getMethod(), request.getRequestURI());

            // 1. Skip if user already authenticated or request for public apis
            if (shouldSkip(request) || SecurityContextHolder.getContext().getAuthentication() != null) {
                filterChain.doFilter(request, response);
                return;
            }

            // 2. Extract Jwt token from bearer
            final String token = extractToken(request);

            if (token == null) {
                // Skip for OAuth/public APIs, allow other security filters (OAuth2)
                // Protected API → must have JWT
                log.warn("Missing Bearer token");
                filterChain.doFilter(request, response);
                return;
            }

            // 3. Validate token
            if (!jwtService.isValid(token) || jwtService.isExpired(token)) {
                log.warn("Invalid token signature or expired token");
                filterChain.doFilter(request, response);
                return;
            }

            // 4. Extract username from token
            String username = jwtService.getUsername(token);
            if (username == null) {
                log.warn("Invalid token signature");
                filterChain.doFilter(request, response);
                return;
            }

            // 5. Get user from repository
            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new UserNotFoundException("No user found"));

            UsernamePasswordAuthenticationToken authenticationToken = UsernamePasswordAuthenticationToken
                    .authenticated(user, null, user.getAuthorities());

            authenticationToken.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );

            if (!user.isEnabled()) {
                filterChain.doFilter(request, response);
                return;
            }
            if (!user.isEmailVerified()) {
                filterChain.doFilter(request, response);
                return;
            }

            // 5. Set user is authenticated
            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            log.info("JwtAuthFilter authenticated user");

        } catch (Exception e) {
            log.error("JWT authentication failed", e);
        }

        // 6. Continue filters
        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private boolean shouldSkip(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.isBlank() || uri.equals("/") ||
                uri.startsWith("/swagger-ui") ||
                uri.startsWith("/v3/api-docs") ||
                uri.startsWith("/swagger-resources") ||
                uri.startsWith("/webjars") ||
                uri.startsWith("/v3/api-docs/swagger-config") ||
                uri.startsWith("/public") ||
                uri.startsWith("/oauth2") ||
                uri.startsWith("/login/oauth2") ||
                uri.startsWith("/error");
    }
}
