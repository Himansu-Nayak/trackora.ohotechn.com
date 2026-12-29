package com.ohotech.trackora.trackora_api.security;

import com.ohotech.trackora.trackora_api.auth.entity.UserSession;
import com.ohotech.trackora.trackora_api.auth.repository.UserSessionRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String AUTH_COOKIE_NAME = "trackora_token";

    private final JwtTokenService jwtTokenService;
    private final ObjectProvider<UserSessionRepository> sessionRepositoryProvider;

    public JwtAuthenticationFilter(
            JwtTokenService jwtTokenService,
            ObjectProvider<UserSessionRepository> sessionRepositoryProvider
    ) {
        this.jwtTokenService = jwtTokenService;
        this.sessionRepositoryProvider = sessionRepositoryProvider;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            extractToken(request)
                    .flatMap(jwtTokenService::parseAndValidate)
                    .filter(this::isSessionActive)
                    .ifPresent(principal -> {
                        var authority = new SimpleGrantedAuthority("ROLE_" + principal.role().name());
                        var authentication = new UsernamePasswordAuthenticationToken(
                                principal,
                                null,
                                List.of(authority)
                        );
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    });
        }

        filterChain.doFilter(request, response);
    }

    private boolean isSessionActive(TrackoraPrincipal principal) {
        if (principal.sessionId() == null) {
            return true;
        }
        UserSessionRepository repo = sessionRepositoryProvider.getIfAvailable();
        if (repo == null) {
            return true;
        }
        return repo.findById(principal.sessionId())
                .map(UserSession::isActive)
                .orElse(false);
    }

    private Optional<String> extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7).trim();
            if (!token.isEmpty()) {
                return Optional.of(token);
            }
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (AUTH_COOKIE_NAME.equals(cookie.getName())
                        && cookie.getValue() != null
                        && !cookie.getValue().isBlank()) {
                    return Optional.of(cookie.getValue().trim());
                }
            }
        }

        return Optional.empty();
    }
}
