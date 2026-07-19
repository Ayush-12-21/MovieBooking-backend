package com.movieticket.movie.config;

import com.movieticket.common.security.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Trusts X-User-Id / X-User-Role headers set by the API Gateway after it has
 * already validated the JWT. Falls back to validating the raw Authorization
 * header itself so the service also works correctly when called directly
 * (bypassing the gateway), e.g. during local development.
 */
@Component
public class HeaderAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public HeaderAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {
        String userIdHeader = request.getHeader("X-User-Id");
        String roleHeader = request.getHeader("X-User-Role");
        String authHeader = request.getHeader("Authorization");

        if (userIdHeader != null && !userIdHeader.isBlank()) {
            authenticate(userIdHeader, roleHeader);
        } else if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtUtil.isTokenValid(token)) {
                authenticate(jwtUtil.extractUserId(token), jwtUtil.extractRole(token));
            }
        }

        filterChain.doFilter(request, response);
    }

    private void authenticate(String userId, String role) {
        String authority = "ROLE_" + (role == null || role.isBlank() ? "USER" : role);
        var auth = new UsernamePasswordAuthenticationToken(
                userId, null, List.of(new SimpleGrantedAuthority(authority)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
