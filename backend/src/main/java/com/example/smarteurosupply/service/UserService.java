package com.example.smarteurosupply.service;

import com.example.smarteurosupply.controller.AuthController;
import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.model.user.UserRole;
import com.example.smarteurosupply.model.user.UserStatus;
import com.example.smarteurosupply.repository.UserRepository;
import com.example.smarteurosupply.util.ImageUtils;
import com.example.smarteurosupply.util.TokenUtils;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

//    TRUNCATE TABLE public.users RESTART IDENTITY CASCADE;

    @Value("${spring.app.profile-dir}")
    private String profileDir;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenUtils tokenUtils;
    private final AuthenticationManager authenticationManager;
    private final TransactionTemplate transactionTemplate;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(profileDir));
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Cacheable(value = "users", key = "#username", unless = "#result == null")
    public User findByUsername(String username) {
        log.debug("Loading user from database: {}", username);
        return userRepository.findByUsername(username).orElse(null);
    }

    public Optional<Object> findByActivationToken(String token) {
        return userRepository.findByActivationToken(token);
    }

    @CacheEvict(value = "users", key = "#user.username")
    @Transactional
    public User update(User user, String newPassword) {
        try {
            if(newPassword != null){
                user.setPassword(passwordEncoder.encode(newPassword));
                log.info("Password updated for user: {}. All existing tokens will be invalidated.", user.getUsername());
            }
            userRepository.save(user);
            userRepository.flush();
            return user;
        } catch (ConstraintViolationException ex) {
            return handleConstraintViolations(ex);
        }
    }

    private User handleConstraintViolations(ConstraintViolationException ex) {
        String errorMessage = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errorMessage);
    }

    @CacheEvict(value = "users", key = "#user.username")
    @Transactional
    public void delete(User user) {
        log.info("Deleting user: {}", user.getUsername());
        userRepository.deleteById(user.getId());
    }

    public User register(User user, MultipartFile image) throws IOException {
        validateEmailAvailable(user.getEmail());
        validateUsernameAvailable(user.getUsername());

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        String token = UUID.randomUUID().toString();
        user.setRole(UserRole.BUYER);
        user.setStatus(UserStatus.INACTIVE);
        user.setActivationToken(token);

        final String username = user.getUsername();

        User savedUser = transactionTemplate.execute(status -> {
            try {
                return userRepository.save(user);
            } catch (ConstraintViolationException ex) {
                status.setRollbackOnly();
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Validation failed");
            }
        });

        try {
            ImageUtils.saveImage(image, profileDir, username);
        } catch (IOException e) {
            userRepository.delete(savedUser);
            log.error("Error while saving image: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save profile image");
        }

        return savedUser;
    }

    public String getImageFilename(String username) throws IOException {
        return ImageUtils.getImageFilename(profileDir, username);
    }

    public AuthController.TokenResult login(String username, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = this.validateUserForLogin((User) authentication.getPrincipal());
        String jwt = tokenUtils.generateToken(user);
        int expiresIn = tokenUtils.getExpiresIn();

        log.info("User '{}' successfully logged in", username);
        return new AuthController.TokenResult(jwt, expiresIn);
    }

    public User validateUserForLogin(User user) throws AuthenticationException {
        if (user.isDeleted()) {
            throw new BadCredentialsException("User account has been deleted.");
        }

        if (user.isInactive()) {
            throw new DisabledException("Your account is not activated. Please activate it using the link sent to your email.");
        }

        if (user.isSuspended()) {
            throw new LockedException("Your account is suspended. You can no longer log in with this account.");
        }

        return user;
    }

    public void validateEmailAvailable(String email) {
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            String message = user.isInactive()
                    ? "Account already exists and must be activated"
                    : "Email already exists";
            throw new ResponseStatusException(HttpStatus.CONFLICT, message);
        }
    }

    public void validateUsernameAvailable(String username) {
        Optional<User> existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
    }

    @CacheEvict(value = "users", key = "#result.username")
    @Transactional
    public User activateUserByToken(String token) {
        User user = (User) findByActivationToken(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invalid verification token"));

        user.setStatus(UserStatus.ACTIVE);
        user.setActivationToken(null);
        update(user, null);

        log.info("User '{}' activated successfully", user.getUsername());
        return user;
    }
}