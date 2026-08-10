package com.resumeanalyzer.service;

import com.resumeanalyzer.api.dto.Dtos.AnalysisDetailResponse;
import com.resumeanalyzer.api.dto.Dtos.AnalysisSummaryResponse;
import com.resumeanalyzer.model.AnalysisResult;
import com.resumeanalyzer.model.CreditTransaction;
import com.resumeanalyzer.model.User;
import com.resumeanalyzer.repository.AnalysisResultRepository;
import com.resumeanalyzer.repository.CreditTransactionRepository;
import com.resumeanalyzer.repository.UserRepository;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class AnalysisService {
    private final com.resumeanalyzer.config.AppProperties properties;
    private final UserRepository users;
    private final AnalysisResultRepository analyses;
    private final CreditTransactionRepository transactions;
    private final JsonService json;
    private final RestTemplate restTemplate = new RestTemplate();

    public AnalysisService(com.resumeanalyzer.config.AppProperties properties, UserRepository users, AnalysisResultRepository analyses, CreditTransactionRepository transactions, JsonService json) {
        this.properties = properties;
        this.users = users;
        this.analyses = analyses;
        this.transactions = transactions;
        this.json = json;
    }

    @Transactional
    public AnalysisDetailResponse analyze(Long userId, MultipartFile file) {
        validateFile(file);
        User user = users.findByIdForUpdate(userId).orElseThrow(() -> AppException.notFound("User not found."));
        if (user.getCredits() < 1) {
            throw new AppException(HttpStatus.PAYMENT_REQUIRED, "INSUFFICIENT_CREDITS", "You need at least 1 credit to analyze a resume.");
        }

        Map<String, Object> aiResult = callAi(file);
        AnalysisResult saved = saveResult(user, file.getOriginalFilename(), aiResult);
        user.setCredits(user.getCredits() - 1);

        CreditTransaction transaction = new CreditTransaction();
        transaction.setUser(user);
        transaction.setAmount(-1);
        transaction.setType("ANALYSIS");
        transaction.setReferenceId(saved.getId());
        transaction.setNote("Resume analysis");
        transactions.save(transaction);
        return toDetail(saved);
    }

    public List<AnalysisSummaryResponse> listForUser(Long userId) {
        return analyses.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toSummary).toList();
    }

    public AnalysisDetailResponse detailForUser(Long userId, Long analysisId) {
        AnalysisResult result = analyses.findById(analysisId).orElseThrow(() -> AppException.notFound("Analysis not found."));
        if (!result.getUser().getId().equals(userId)) {
            throw AppException.forbidden("You cannot access this analysis.");
        }
        return toDetail(result);
    }

    public List<AnalysisSummaryResponse> latestForAdmin() {
        return analyses.findTop100ByOrderByCreatedAtDesc().stream().map(this::toSummary).toList();
    }

    public AnalysisDetailResponse toDetail(AnalysisResult result) {
        return new AnalysisDetailResponse(
                result.getId(),
                result.getFileName(),
                result.getCandidateName(),
                result.getCandidateEmail(),
                result.getMobileNumber(),
                result.getPredictedField(),
                result.getCandidateLevel(),
                result.getResumeScore(),
                result.getNoOfPages(),
                json.read(result.getSkillsJson()),
                json.read(result.getRecommendedSkillsJson()),
                json.read(result.getRecommendedCoursesJson()),
                json.read(result.getScoreBreakdownJson()),
                result.getCreatedAt()
        );
    }

    private AnalysisSummaryResponse toSummary(AnalysisResult result) {
        return new AnalysisSummaryResponse(result.getId(), result.getFileName(), result.getCandidateName(), result.getPredictedField(), result.getCandidateLevel(), result.getResumeScore(), result.getNoOfPages(), result.getCreatedAt());
    }

    private AnalysisResult saveResult(User user, String fallbackFileName, Map<String, Object> ai) {
        AnalysisResult result = new AnalysisResult();
        result.setUser(user);
        result.setFileName(string(ai.get("fileName"), fallbackFileName));
        result.setCandidateName(string(ai.get("name"), null));
        result.setCandidateEmail(string(ai.get("email"), null));
        result.setMobileNumber(string(ai.get("mobileNumber"), null));
        result.setPredictedField(string(ai.get("predictedField"), "NA"));
        result.setCandidateLevel(string(ai.get("candidateLevel"), "NA"));
        result.setResumeScore(number(ai.get("resumeScore")));
        result.setNoOfPages(number(ai.get("noOfPages")));
        result.setSkillsJson(json.write(ai.getOrDefault("skills", List.of())));
        result.setRecommendedSkillsJson(json.write(ai.getOrDefault("recommendedSkills", List.of())));
        result.setRecommendedCoursesJson(json.write(ai.getOrDefault("recommendedCourses", List.of())));
        result.setScoreBreakdownJson(json.write(ai.getOrDefault("scoreBreakdown", List.of())));
        return analyses.save(result);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> callAi(MultipartFile file) {
        try {
            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", resource);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            ResponseEntity<Map> response = restTemplate.exchange(properties.aiServiceUrl() + "/api/analyze", HttpMethod.POST, new HttpEntity<>(body, headers), Map.class);
            return response.getBody();
        } catch (Exception e) {
            throw new AppException(HttpStatus.BAD_GATEWAY, "AI_SERVICE_ERROR", "Resume analysis service failed.");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw AppException.validation("Resume PDF is required.");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw AppException.validation("Resume PDF must be 5MB or smaller.");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!name.endsWith(".pdf")) {
            throw AppException.validation("Only PDF files are supported.");
        }
        try {
            byte[] bytes = file.getBytes();
            if (bytes.length < 4 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F') {
                throw AppException.validation("Uploaded file is not a valid PDF.");
            }
        } catch (IOException e) {
            throw AppException.validation("Could not read uploaded file.");
        }
    }

    private String string(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }

    private int number(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return 0;
    }
}

