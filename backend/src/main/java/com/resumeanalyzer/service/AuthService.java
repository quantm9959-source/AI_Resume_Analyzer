package com.resumeanalyzer.service;

import com.resumeanalyzer.api.dto.Dtos.*;
import com.resumeanalyzer.config.AppProperties;
import com.resumeanalyzer.model.*;
import com.resumeanalyzer.repository.RefreshTokenRepository;
import com.resumeanalyzer.repository.UserRepository;
import com.resumeanalyzer.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {
    private static final int FREE_CREDITS = 2;

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AppProperties properties;
    private final UserMapper mapper;

    public AuthService(UserRepository users, RefreshTokenRepository refreshTokens, PasswordEncoder passwordEncoder, JwtService jwtService, AppProperties properties, UserMapper mapper) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.properties = properties;
        this.mapper = mapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new AppException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "Email is already registered.");
        }
        User user = new User();
        user.setEmail(email);
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setProvider(AuthProvider.LOCAL);
        user.setRole(Role.CANDIDATE);
        user.setCredits(FREE_CREDITS);
        users.save(user);
        return tokensFor(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "BAD_CREDENTIALS", "Invalid email or password."));
        if (user.getPasswordHash() == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "BAD_CREDENTIALS", "Invalid email or password.");
        }
        return tokensFor(user);
    }

    @Transactional
    public AuthResponse googleLogin(GoogleLoginRequest request) {
        // V1 portfolio mode: frontend Google identity provider can be wired later with real idToken verification.
        User user = users.findByEmailIgnoreCase(request.email()).orElseGet(() -> {
            User created = new User();
            created.setEmail(request.email().toLowerCase());
            created.setFullName(request.fullName().trim());
            created.setProvider(AuthProvider.GOOGLE);
            created.setRole(Role.CANDIDATE);
            created.setCredits(FREE_CREDITS);
            return users.save(created);
        });
        return tokensFor(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        RefreshToken token = refreshTokens.findByTokenHash(hash(request.refreshToken()))
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "Refresh token is invalid."));
        if (token.isRevoked() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "Refresh token is invalid.");
        }
        token.setRevoked(true);
        return tokensFor(token.getUser());
    }

    @Transactional
    public void seedAdmin() {
        if (users.existsByEmailIgnoreCase(properties.adminEmail())) {
            return;
        }
        User admin = new User();
        admin.setEmail(properties.adminEmail().toLowerCase());
        admin.setFullName("Resume Analyzer Admin");
        admin.setPasswordHash(passwordEncoder.encode(properties.adminPassword()));
        admin.setProvider(AuthProvider.LOCAL);
        admin.setRole(Role.ADMIN);
        admin.setCredits(0);
        users.save(admin);
    }

    private AuthResponse tokensFor(User user) {
        String rawRefresh = UUID.randomUUID() + "." + UUID.randomUUID();
        RefreshToken refresh = new RefreshToken();
        refresh.setUser(user);
        refresh.setTokenHash(hash(rawRefresh));
        refresh.setExpiresAt(Instant.now().plusSeconds(properties.jwtRefreshDays() * 86400));
        refreshTokens.save(refresh);
        return new AuthResponse(jwtService.createAccessToken(user), rawRefresh, mapper.toResponse(user));
    }

    private String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
