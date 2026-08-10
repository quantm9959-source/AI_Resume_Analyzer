package com.resumeanalyzer.api;

import com.resumeanalyzer.api.dto.Dtos.CreditResponse;
import com.resumeanalyzer.api.dto.Dtos.UserResponse;
import com.resumeanalyzer.repository.UserRepository;
import com.resumeanalyzer.security.SecurityUtils;
import com.resumeanalyzer.service.AppException;
import com.resumeanalyzer.service.UserMapper;
import org.springframework.web.bind.annotation.*;

@RestController
public class MeController {
    private final UserRepository users;
    private final UserMapper mapper;

    public MeController(UserRepository users, UserMapper mapper) {
        this.users = users;
        this.mapper = mapper;
    }

    @GetMapping("/api/me")
    UserResponse me() {
        return mapper.toResponse(users.findById(SecurityUtils.currentUser().id()).orElseThrow(() -> AppException.notFound("User not found.")));
    }

    @GetMapping("/api/me/credits")
    CreditResponse credits() {
        return new CreditResponse(users.findById(SecurityUtils.currentUser().id()).orElseThrow(() -> AppException.notFound("User not found.")).getCredits());
    }
}

