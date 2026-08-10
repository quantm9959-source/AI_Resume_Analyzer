package com.resumeanalyzer.repository;

import com.resumeanalyzer.model.CreditPackage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditPackageRepository extends JpaRepository<CreditPackage, Long> {
    List<CreditPackage> findByActiveTrueOrderByCreditsAsc();
}

