package com.resumeanalyzer.api;

import com.resumeanalyzer.api.dto.Dtos.*;
import com.resumeanalyzer.model.Purchase;
import com.resumeanalyzer.repository.*;
import com.resumeanalyzer.service.AnalysisService;
import com.resumeanalyzer.service.CreditService;
import com.resumeanalyzer.service.UserMapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository users;
    private final PurchaseRepository purchases;
    private final AnalysisResultRepository analyses;
    private final AnalysisService analysisService;
    private final CreditService creditService;
    private final UserMapper userMapper;

    public AdminController(UserRepository users, PurchaseRepository purchases, AnalysisResultRepository analyses, AnalysisService analysisService, CreditService creditService, UserMapper userMapper) {
        this.users = users;
        this.purchases = purchases;
        this.analyses = analyses;
        this.analysisService = analysisService;
        this.creditService = creditService;
        this.userMapper = userMapper;
    }

    @GetMapping("/users")
    List<UserResponse> users() {
        return users.findAll().stream().map(userMapper::toResponse).toList();
    }

    @GetMapping("/analyses")
    List<AnalysisSummaryResponse> analyses() {
        return analysisService.latestForAdmin();
    }

    @GetMapping("/purchases")
    List<PurchaseResponse> purchases() {
        return purchases.findTop100ByOrderByCreatedAtDesc().stream().map(this::toPurchaseResponse).toList();
    }

    @PostMapping("/users/{id}/credits/adjust")
    void adjustCredits(@PathVariable Long id, @Valid @RequestBody CreditAdjustRequest request) {
        creditService.adjust(id, request.amount(), request.note());
    }

    @GetMapping("/stats")
    AdminStatsResponse stats() {
        List<Map<String, Object>> fields = analyses.countByPredictedField().stream()
                .map(row -> Map.of("field", row[0], "count", row[1]))
                .toList();
        return new AdminStatsResponse(users.count(), analyses.count(), purchases.count(), users.sumCredits(), fields);
    }

    @GetMapping("/exports/analyses.csv")
    void exportCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=analyses.csv");
        response.getWriter().println("id,fileName,candidateName,predictedField,candidateLevel,resumeScore,noOfPages,createdAt");
        for (AnalysisSummaryResponse item : analysisService.latestForAdmin()) {
            response.getWriter().printf("%d,%s,%s,%s,%s,%d,%d,%s%n",
                    item.id(),
                    csv(item.fileName()),
                    csv(item.candidateName()),
                    csv(item.predictedField()),
                    csv(item.candidateLevel()),
                    item.resumeScore(),
                    item.noOfPages(),
                    item.createdAt());
        }
    }

    private PurchaseResponse toPurchaseResponse(Purchase purchase) {
        return new PurchaseResponse(purchase.getId(), purchase.getCreditPackage().getId(), purchase.getCredits(), purchase.getAmountCents(), purchase.getCurrency(), purchase.getStatus(), purchase.getCreatedAt());
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}

