package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.model.user.UserRole;
import com.example.smarteurosupply.model.user.UserStatus;
import com.example.smarteurosupply.repository.UserRepository;
import com.example.smarteurosupply.util.ImageUtils;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Value("${spring.app.profile-dir}")
    private String profileDir;

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) throws IOException {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(profileDir));
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<Object> findByActivationToken(String token) {
        return userRepository.findByActivationToken(token);
    }

    public List<User> findAllManagers() {
        return userRepository.findAllByRole(UserRole.MANAGER);
    }

    public List<User> findAllBuyers(){
        return userRepository.findAllByRole(UserRole.BUYER);
    }

    @Transactional
    public User insert(User user) {
        try {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);
            userRepository.flush();
            return user;
        } catch (ConstraintViolationException ex) {
            return handleConstraintViolations(ex);
        }
    }

    @Transactional
    public User update(User user, String newPassword) {
        try {
            if(newPassword != null){
                user.setPassword(passwordEncoder.encode(newPassword));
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

    @Transactional
    public void delete(User user) {
        userRepository.deleteById(user.getId());
    }

    @Transactional
    public User registerUser(User user, MultipartFile image) throws IOException {
        String token = UUID.randomUUID().toString();

        user.setRole(UserRole.BUYER);
        user.setStatus(UserStatus.INACTIVE);
        user.setActivationToken(token);
        user = this.insert(user);

        ImageUtils.saveImage(image, profileDir, user.getUsername());
        return user;
    }

    public Path findImagePath(String filename) throws IOException {
        return ImageUtils.getImagePath(profileDir, filename);
    }
}
