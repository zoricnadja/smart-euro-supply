package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.user.UserResponse;
import com.example.smarteurosupply.mapper.UserMapper;
import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @PreAuthorize("hasAnyAuthority('BUYER', 'MANAGER', 'SUPER_MANAGER')")
    @GetMapping("/whoami")
    public ResponseEntity<?> user(Authentication authentication, HttpServletRequest request) {
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with username: " + username);
        }
        UserResponse dto = userMapper.toDto(user);

        String baseUrl = request.getScheme() + "://" +
                request.getServerName();

        dto.setImageUrl(baseUrl + "/api/v1/files/profiles/" + user.getUsername());

        return ResponseEntity.ok(dto);
    }
}
