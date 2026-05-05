package com.openbanking.finlink.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;

@Entity
public class BankConnection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;

    private String institutionName;
    private String accessKey;
    private String country;
    private String status;
    private LocalDate lastSyncedAt;

    protected BankConnection() {
    }

    public BankConnection(User owner, String institutionName, String accessKey, String country, String status, LocalDate lastSyncedAt) {
        this.owner = owner;
        this.institutionName = institutionName;
        this.accessKey = accessKey;
        this.country = country;
        this.status = status;
        this.lastSyncedAt = lastSyncedAt;
    }

    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public String getInstitutionName() {
        return institutionName;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public String getCountry() {
        return country;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getLastSyncedAt() {
        return lastSyncedAt;
    }
}
