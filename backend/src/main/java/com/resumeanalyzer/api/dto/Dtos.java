package com.resumeanalyzer.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class Dtos {
    private Dtos() {
    }

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Size(min = 8, max = 100) String password
    ) {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    public record GoogleLoginRequest(@Email @NotBlank String email, @NotBlank String fullName, String idToken) {}

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record AuthResponse(String accessToken, String refreshToken, UserResponse user) {}

    public record UserResponse(Long id, String email, String fullName, String role, int credits, Instant createdAt) {}

    public record CreditResponse(int credits) {}

    public record CreditPackageResponse(Long id, String name, int credits, int priceCents, String currency) {}

    public record PurchaseRequest(@NotNull Long packageId) {}

    public record PurchaseResponse(Long id, Long packageId, int credits, int amountCents, String currency, String status, Instant createdAt) {}

    public record CreditAdjustRequest(@Min(-1000) int amount, @NotBlank @Size(max = 500) String note) {}

    public record AnalysisSummaryResponse(
            Long id,
            String fileName,
            String candidateName,
            String predictedField,
            String candidateLevel,
            int resumeScore,
            int noOfPages,
            Instant createdAt
    ) {}

    public record AnalysisDetailResponse(
            Long id,
            String fileName,
            String candidateName,
            String candidateEmail,
            String mobileNumber,
            String predictedField,
            String candidateLevel,
            int resumeScore,
            int noOfPages,
            Object skills,
            Object recommendedSkills,
            Object recommendedCourses,
            Object scoreBreakdown,
            Instant createdAt
    ) {}

    public record AdminStatsResponse(long users, long analyses, long purchases, long creditsInCirculation, List<Map<String, Object>> predictedFields) {}
}

