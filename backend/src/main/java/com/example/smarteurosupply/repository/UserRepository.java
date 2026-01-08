package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.users.User;
import com.example.smarteurosupply.model.users.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<Object> findByActivationToken(String token);
    List<User> findAllByRole(UserRole role);
}
