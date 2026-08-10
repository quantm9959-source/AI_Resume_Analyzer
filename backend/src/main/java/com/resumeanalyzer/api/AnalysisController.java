package com.resumeanalyzer.api;

import com.resumeanalyzer.api.dto.Dtos.AnalysisDetailResponse;
import com.resumeanalyzer.api.dto.Dtos.AnalysisSummaryResponse;
import com.resumeanalyzer.security.SecurityUtils;
import com.resumeanalyzer.service.AnalysisService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/analyses")
public class AnalysisController {
    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping
    AnalysisDetailResponse analyze(@RequestPart("file") MultipartFile file) {
        return analysisService.analyze(SecurityUtils.currentUser().id(), file);
    }

    @GetMapping
    List<AnalysisSummaryResponse> list() {
        return analysisService.listForUser(SecurityUtils.currentUser().id());
    }

    @GetMapping("/{id}")
    AnalysisDetailResponse detail(@PathVariable Long id) {
        return analysisService.detailForUser(SecurityUtils.currentUser().id(), id);
    }
}

