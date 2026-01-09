package com.example.smarteurosupply.mapper;

import com.example.smarteurosupply.dto.user.RegisterRequest;
import com.example.smarteurosupply.dto.user.UserResponse;
import com.example.smarteurosupply.model.user.User;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    private final ModelMapper modelMapper;

    public UserMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public UserResponse toDto(User user) {
        return modelMapper.map(user, UserResponse.class);
    }

    public User toUser(RegisterRequest dto){
        return modelMapper.map(dto, User.class);
    }

}