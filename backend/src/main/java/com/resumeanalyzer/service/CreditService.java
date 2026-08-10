package com.resumeanalyzer.service;

import com.resumeanalyzer.api.dto.Dtos.CreditPackageResponse;
import com.resumeanalyzer.api.dto.Dtos.PurchaseResponse;
import com.resumeanalyzer.model.CreditPackage;
import com.resumeanalyzer.model.CreditTransaction;
import com.resumeanalyzer.model.Purchase;
import com.resumeanalyzer.model.User;
import com.resumeanalyzer.repository.CreditPackageRepository;
import com.resumeanalyzer.repository.CreditTransactionRepository;
import com.resumeanalyzer.repository.PurchaseRepository;
import com.resumeanalyzer.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CreditService {
    private final CreditPackageRepository packages;
    private final PurchaseRepository purchases;
    private final UserRepository users;
    private final CreditTransactionRepository transactions;

    public CreditService(CreditPackageRepository packages, PurchaseRepository purchases, UserRepository users, CreditTransactionRepository transactions) {
        this.packages = packages;
        this.purchases = purchases;
        this.users = users;
        this.transactions = transactions;
    }

    public List<CreditPackageResponse> packages() {
        return packages.findByActiveTrueOrderByCreditsAsc().stream().map(this::toPackageResponse).toList();
    }

    @Transactional
    public PurchaseResponse purchase(Long userId, Long packageId) {
        User user = users.findByIdForUpdate(userId).orElseThrow(() -> AppException.notFound("User not found."));
        CreditPackage creditPackage = packages.findById(packageId)
                .filter(CreditPackage::isActive)
                .orElseThrow(() -> AppException.notFound("Credit package not found."));

        Purchase purchase = new Purchase();
        purchase.setUser(user);
        purchase.setCreditPackage(creditPackage);
        purchase.setCredits(creditPackage.getCredits());
        purchase.setAmountCents(creditPackage.getPriceCents());
        purchase.setCurrency(creditPackage.getCurrency());
        purchase.setStatus("COMPLETED");
        purchase.setCompletedAt(Instant.now());
        purchases.save(purchase);

        user.setCredits(user.getCredits() + creditPackage.getCredits());
        CreditTransaction transaction = new CreditTransaction();
        transaction.setUser(user);
        transaction.setAmount(creditPackage.getCredits());
        transaction.setType("PURCHASE");
        transaction.setReferenceId(purchase.getId());
        transaction.setNote("Mock purchase auto-completed");
        transactions.save(transaction);
        return toPurchaseResponse(purchase);
    }

    @Transactional
    public void adjust(Long userId, int amount, String note) {
        if (amount == 0) {
            throw AppException.validation("Amount must not be zero.");
        }
        User user = users.findByIdForUpdate(userId).orElseThrow(() -> AppException.notFound("User not found."));
        if (user.getCredits() + amount < 0) {
            throw new AppException(HttpStatus.UNPROCESSABLE_ENTITY, "NEGATIVE_CREDITS", "Credit balance cannot become negative.");
        }
        user.setCredits(user.getCredits() + amount);
        CreditTransaction transaction = new CreditTransaction();
        transaction.setUser(user);
        transaction.setAmount(amount);
        transaction.setType("ADMIN_ADJUSTMENT");
        transaction.setNote(note);
        transactions.save(transaction);
    }

    CreditPackageResponse toPackageResponse(CreditPackage creditPackage) {
        return new CreditPackageResponse(creditPackage.getId(), creditPackage.getName(), creditPackage.getCredits(), creditPackage.getPriceCents(), creditPackage.getCurrency());
    }

    PurchaseResponse toPurchaseResponse(Purchase purchase) {
        return new PurchaseResponse(purchase.getId(), purchase.getCreditPackage().getId(), purchase.getCredits(), purchase.getAmountCents(), purchase.getCurrency(), purchase.getStatus(), purchase.getCreatedAt());
    }
}

