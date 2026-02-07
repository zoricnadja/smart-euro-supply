package com.example.smarteurosupply.model.user;

import com.example.smarteurosupply.model.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;

@Entity
@SQLDelete(sql = "UPDATE users SET is_deleted = true WHERE id = ?")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "users", indexes = {
        @Index(name = "idx_user_username", columnList = "username", unique = true),

        @Index(name = "idx_user_email", columnList = "email", unique = true),

        @Index(name = "idx_user_status_deleted", columnList = "status, is_deleted"),

        @Index(name = "idx_user_activation_token", columnList = "activationToken")
})
public class User extends BaseEntity implements UserDetails, Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotBlank(message = "Username is required")
    private String username;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    private String activationToken;

    private Timestamp lastPasswordResetDate;

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(this.getRole().name());
        return Collections.singletonList(authority);
    }

    public void setPassword(String password){
        Timestamp now = new Timestamp(new Date().getTime());
        this.setLastPasswordResetDate(now);
        this.password = password;
    }

    public boolean isInactive(){
        return this.status.equals(UserStatus.INACTIVE);
    }

    public boolean isSuspended(){
        return this.status.equals(UserStatus.SUSPENDED);
    }

    public boolean isPasswordChangeRequired() {
        return this.status.equals(UserStatus.PASSWORD_CHANGE_REQUIRED);
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isAccountNonLocked() {
        return this.status != null && !this.status.equals(UserStatus.SUSPENDED);
    }

    @Override
    @JsonIgnore
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    @JsonIgnore
    public boolean isEnabled() {
        return this.status != null && (this.status.equals(UserStatus.ACTIVE) || this.status.equals(UserStatus.PASSWORD_CHANGE_REQUIRED));
    }
}