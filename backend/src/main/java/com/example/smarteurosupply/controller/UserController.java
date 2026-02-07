package com.example.smarteurosupply.controller;

import com.example.smarteurosupply.dto.user.RegisterRequest;
import com.example.smarteurosupply.dto.user.UserResponse;
import com.example.smarteurosupply.mapper.UserMapper;
import com.example.smarteurosupply.model.user.User;
import com.example.smarteurosupply.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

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

    @PreAuthorize("hasAuthority('SUPER_MANAGER')")
    @GetMapping("/managers")
    public ResponseEntity<List<UserResponse>> getManagers() {
        return ResponseEntity.ok(userService.findAllManagers().stream().map(userMapper::toDto).toList());
    }

    @PreAuthorize("hasAuthority('SUPER_MANAGER')")
    @PostMapping(value = "/managers", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponse> createManager(@Valid @RequestPart("data") RegisterRequest request, @RequestPart("image") MultipartFile image) throws IOException {
        User user = userService.createManager(userMapper.toUser(request), image);
        return new ResponseEntity<>(userMapper.toDto(user), HttpStatus.CREATED);
    }

    @PreAuthorize("hasAuthority('SUPER_MANAGER')")
    @PutMapping("/managers/{id}/toggle-suspend")
    public ResponseEntity<UserResponse> toggleSuspendManager(@PathVariable Long id) {
        userService.toggleSuspendManager(id);
        return ResponseEntity.ok().build();
    }
}
