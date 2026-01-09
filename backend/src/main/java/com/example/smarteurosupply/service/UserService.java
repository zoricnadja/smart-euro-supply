package com.example.smarteurosupply.service;

import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.model.user.UserRole;
import com.example.smarteurosupply.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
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

}
