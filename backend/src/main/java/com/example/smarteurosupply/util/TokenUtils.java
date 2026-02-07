package com.example.smarteurosupply.util;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import com.example.smarteurosupply.model.user.User;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;

@Component
@Slf4j
public class TokenUtils {

    @Value("${spring.jwt.app-name}")
    private String appName;

    @Value("${spring.jwt.secret}")
    private String secret;

    @Getter
    @Value("${spring.jwt.expires-in}")
    private int expiresIn;

    @Value("${spring.jwt.auth-header}")
    private String authHeader;

    private static final String AUDIENCE_WEB = "web";
    private final SignatureAlgorithm SIGNATURE_ALGORITHM = SignatureAlgorithm.HS512;

    public String generateToken(User user) {
        return Jwts.builder()
                .setIssuer(appName)
                .setSubject(user.getUsername())
                .setAudience(AUDIENCE_WEB)
                .setIssuedAt(new Date())
                .claim("role", user.getRole().name())
                .claim("userId", user.getId())
                .claim("status", user.getStatus().name())
                .claim("email", user.getEmail())
                .claim("passwordResetDate", user.getLastPasswordResetDate() != null
                        ? user.getLastPasswordResetDate().getTime()
                        : null)
                .setExpiration(generateExpirationDate())
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), SIGNATURE_ALGORITHM)
                .compact();
    }

    private Date generateExpirationDate() {
        return new Date(new Date().getTime() + expiresIn);
    }

    public String getToken(HttpServletRequest request) {
        String authHeader = getAuthHeaderFromHeader(request);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    public String getUsernameFromToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            log.debug("Token is null or empty");
            return null;
        }
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            return claims != null ? claims.getSubject() : null;
        } catch (ExpiredJwtException ex) {
            log.debug("Token expired: {}", ex.getMessage());
            throw ex;
        } catch (Exception e) {
            log.error("Error parsing token: {}", e.getMessage());
            return null;
        }
    }

    public Long getUserIdFromToken(String token) {
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            return claims != null ? claims.get("userId", Long.class) : null;
        } catch (Exception e) {
            log.error("Error getting userId from token: {}", e.getMessage());
            return null;
        }
    }

    public String getRoleFromToken(String token) {
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            return claims != null ? claims.get("role", String.class) : null;
        } catch (Exception e) {
            log.error("Error getting role from token: {}", e.getMessage());
            return null;
        }
    }

    public String getEmailFromToken(String token) {
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            return claims != null ? claims.get("email", String.class) : null;
        } catch (Exception e) {
            log.error("Error getting email from token: {}", e.getMessage());
            return null;
        }
    }

    public String getStatusFromToken(String token) {
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            return claims != null ? claims.get("status", String.class) : null;
        } catch (Exception e) {
            log.error("Error getting status from token: {}", e.getMessage());
            return null;
        }
    }

    public Date getPasswordResetDateFromToken(String token) {
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            if (claims == null) return null;
            Long timestamp = claims.get("passwordResetDate", Long.class);
            return timestamp != null ? new Date(timestamp) : null;
        } catch (Exception e) {
            log.error("Error getting passwordResetDate from token: {}", e.getMessage());
            return null;
        }
    }

    public Date getIssuedAtDateFromToken(String token) {
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            return claims != null ? claims.getIssuedAt() : null;
        } catch (ExpiredJwtException ex) {
            throw ex;
        } catch (Exception e) {
            log.error("Error getting issuedAt from token: {}", e.getMessage());
            return null;
        }
    }

    public String getAudienceFromToken(String token) {
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            return claims != null ? claims.getAudience() : null;
        } catch (ExpiredJwtException ex) {
            throw ex;
        } catch (Exception e) {
            return null;
        }
    }

    public Date getExpirationDateFromToken(String token) {
        try {
            final Claims claims = this.getAllClaimsFromToken(token);
            return claims != null ? claims.getExpiration() : null;
        } catch (ExpiredJwtException ex) {
            throw ex;
        } catch (Exception e) {
            return null;
        }
    }

    private Claims getAllClaimsFromToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException ex) {
            log.debug("Token expired in getAllClaimsFromToken");
            throw ex;
        } catch (Exception e) {
            log.error("Error in getAllClaimsFromToken: {}", e.getMessage());
            return null;
        }
    }

    public Boolean validateToken(String token) {
        try {
            final Claims claims = getAllClaimsFromToken(token);
            if (claims == null) {
                return false;
            }

            final String username = claims.getSubject();
            final Date issuedAt = claims.getIssuedAt();
            final Date expiration = claims.getExpiration();

            Long passwordResetTimestamp = claims.get("passwordResetDate", Long.class);
            Date passwordResetDate = passwordResetTimestamp != null ? new Date(passwordResetTimestamp) : null;

            boolean isUsernameValid = username != null && !username.isEmpty();
            boolean isNotExpired = expiration != null && expiration.after(new Date());
            boolean isNotBeforePasswordReset = !isCreatedBeforeLastPasswordReset(issuedAt, passwordResetDate);

            return isUsernameValid && isNotExpired && isNotBeforePasswordReset;
        } catch (ExpiredJwtException e) {
            log.debug("Token expired");
            return false;
        } catch (Exception e) {
            log.error("Token validation error: {}", e.getMessage());
            return false;
        }
    }

    @Deprecated
    public Boolean validateToken(String token, UserDetails userDetails) {
        User user = (User) userDetails;
        final String username = getUsernameFromToken(token);
        final Date created = getIssuedAtDateFromToken(token);

        return (username != null
                && username.equals(userDetails.getUsername())
                && !isCreatedBeforeLastPasswordReset(created, user.getLastPasswordResetDate()));
    }

    private Boolean isCreatedBeforeLastPasswordReset(Date created, Date lastPasswordReset) {
        return (lastPasswordReset != null && created.before(lastPasswordReset));
    }

    public String getAuthHeaderFromHeader(HttpServletRequest request) {
        return request.getHeader(authHeader);
    }
}