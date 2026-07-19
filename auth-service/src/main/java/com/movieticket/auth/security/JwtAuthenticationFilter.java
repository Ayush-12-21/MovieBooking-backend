package com.movieticket.auth.security;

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
 * Auth Service also validates its own JWTs directly (in addition to the
 * gateway) so that /profile works correctly even when the service is called
 * directly (e.g. during local development without the gateway running).
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        String userIdHeader = request.getHeader("X-User-Id");
        String roleHeader = request.getHeader("X-User-Role");

        // Prefer headers already validated by the API Gateway; fall back to
        // validating the raw token ourselves (direct calls / local dev).
        if (userIdHeader != null && !userIdHeader.isBlank()) {
            setAuthentication(userIdHeader, roleHeader);
        } else if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtUtil.isTokenValid(token)) {
                setAuthentication(jwtUtil.extractUserId(token), jwtUtil.extractRole(token));
            }
        }

        filterChain.doFilter(request, response);
    }

    private void setAuthentication(String userId, String role) {
        String authority = "ROLE_" + (role == null || role.isBlank() ? "USER" : role);
        var auth = new UsernamePasswordAuthenticationToken(
                userId, null, List.of(new SimpleGrantedAuthority(authority)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
