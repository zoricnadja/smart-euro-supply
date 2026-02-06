package com.example.smarteurosupply.security.auth;

import java.io.IOException;

import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.model.user.UserRole;
import com.example.smarteurosupply.model.user.UserStatus;
import java.util.List;

import com.example.smarteurosupply.util.TokenUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.ExpiredJwtException;

@Slf4j
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final TokenUtils tokenUtils;

    public TokenAuthenticationFilter(TokenUtils tokenUtils) {
        this.tokenUtils = tokenUtils;
    }

    @Override
    public void doFilterInternal(@NonNull HttpServletRequest request,
                                 @NonNull HttpServletResponse response,
                                 @NonNull FilterChain chain)
            throws IOException, ServletException {

        String authToken = tokenUtils.getToken(request);

        try {
            if (authToken != null) {
                if (tokenUtils.validateToken(authToken)) {
                    String username = tokenUtils.getUsernameFromToken(authToken);
                    Long userId = tokenUtils.getUserIdFromToken(authToken);
                    String role = tokenUtils.getRoleFromToken(authToken);
                    String status = tokenUtils.getStatusFromToken(authToken);
                    String email = tokenUtils.getEmailFromToken(authToken);

                    if (username != null && userId != null && role != null && status != null) {
                        UserDetails userDetails = createUserDetailsFromToken(
                                userId, username, role, status, email
                        );

                        TokenBasedAuthentication authentication = new TokenBasedAuthentication(userDetails);
                        authentication.setToken(authToken);
                        authentication.setAuthenticated(true);
                        SecurityContextHolder.getContext().setAuthentication(authentication);

                        log.debug("User '{}' authenticated from token without DB call", username);
                    } else {
                        log.warn("Token is missing required claims");
                    }
                } else {
                    log.debug("Token validation failed");
                }
            }
        } catch (ExpiredJwtException ex) {
            log.debug("Token expired: {}", ex.getMessage());
        } catch (Exception e) {
            log.error("Failed to set user authentication in security context", e);
        }

        chain.doFilter(request, response);
    }

    private UserDetails createUserDetailsFromToken(Long userId, String username, String role, String status, String email) {
        User user = new User();
        user.setId(userId);
        user.setUsername(username);
        user.setRole(UserRole.valueOf(role));
        user.setStatus(UserStatus.valueOf(status));
        user.setPassword("");
        user.setEmail(email);
        return user;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.equals("/api/v1/auth/register") ||
                path.equals("/api/v1/auth/login") ||
                path.startsWith("/api/v1/auth/activate") ||
                path.startsWith("/actuator/") ||
                path.startsWith("/images/");
    }
}