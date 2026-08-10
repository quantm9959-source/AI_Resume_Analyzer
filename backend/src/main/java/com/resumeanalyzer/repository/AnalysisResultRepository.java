package com.resumeanalyzer.repository;

import com.resumeanalyzer.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {
    List<AnalysisResult> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<AnalysisResult> findTop100ByOrderByCreatedAtDesc();
    long countByUserId(Long userId);

    @Query("select coalesce(a.predictedField, 'NA'), count(a) from AnalysisResult a group by coalesce(a.predictedField, 'NA')")
    List<Object[]> countByPredictedField();
}

