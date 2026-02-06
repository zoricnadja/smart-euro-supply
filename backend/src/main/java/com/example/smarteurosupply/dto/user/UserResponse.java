package com.example.smarteurosupply.dto.user;

import com.example.smarteurosupply.model.user.UserRole;
import com.example.smarteurosupply.model.user.UserStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponse {
    private Long id;
    private String email;
    private String username;
    private String imageUrl;
    private UserRole role;
    private UserStatus status;
}