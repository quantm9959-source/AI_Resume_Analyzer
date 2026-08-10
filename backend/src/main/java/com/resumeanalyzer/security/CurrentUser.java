package com.resumeanalyzer.security;

import com.resumeanalyzer.model.Role;

public record CurrentUser(Long id, String email, Role role) {
}

