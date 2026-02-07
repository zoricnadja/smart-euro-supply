package com.example.smarteurosupply.repository;

import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.model.user.UserRole;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<Object> findByActivationToken(String token);
    List<User> findAllByRole(UserRole role);

    @CacheEvict(value = "users", key = "#user.username")
    <S extends User> S save(S user);
}
