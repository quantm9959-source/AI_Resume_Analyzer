package com.resumeanalyzer.service;

import com.resumeanalyzer.api.dto.Dtos.UserResponse;
import com.resumeanalyzer.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFullName(), user.getRole().name(), user.getCredits(), user.getCreatedAt());
    }
}

