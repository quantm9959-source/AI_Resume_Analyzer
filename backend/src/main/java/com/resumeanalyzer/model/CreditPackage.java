package com.resumeanalyzer.model;

import jakarta.persistence.*;

@Entity
@Table(name = "credit_packages")
public class CreditPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int credits;
    private int priceCents;
    private String currency;
    private boolean active = true;

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getCredits() { return credits; }
    public int getPriceCents() { return priceCents; }
    public String getCurrency() { return currency; }
    public boolean isActive() { return active; }
}

