package com.resumeanalyzer.api;

import com.resumeanalyzer.api.dto.Dtos.*;
import com.resumeanalyzer.security.SecurityUtils;
import com.resumeanalyzer.service.CreditService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CreditController {
    private final CreditService creditService;

    public CreditController(CreditService creditService) {
        this.creditService = creditService;
    }

    @GetMapping("/api/credit-packages")
    List<CreditPackageResponse> packages() {
        return creditService.packages();
    }

    @PostMapping("/api/purchases")
    PurchaseResponse purchase(@Valid @RequestBody PurchaseRequest request) {
        return creditService.purchase(SecurityUtils.currentUser().id(), request.packageId());
    }
}

