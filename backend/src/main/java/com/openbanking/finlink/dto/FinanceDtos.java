package com.openbanking.finlink.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class FinanceDtos {
    private FinanceDtos() {
    }

    public record AccountView(
            Long id,
            Long connectionId,
            String institution,
            String name,
            String type,
            String currency,
            BigDecimal balance
    ) {
    }

    public record ConnectionView(
            Long id,
            String institutionName,
            String country,
            String status,
            LocalDate lastSyncedAt
    ) {
    }

    public record AddBankRequest(
            @NotBlank String institutionName,
            @NotBlank @Pattern(regexp = "^[A-Za-z0-9]+$", message = "La llave solo puede contener letras y numeros")
            String accessKey
    ) {
    }

    public record TransactionView(
            Long id,
            String institutionName,
            String accountName,
            String description,
            String category,
            BigDecimal amount,
            LocalDate occurredAt
    ) {
    }

    public record AggregationSummary(
            BigDecimal totalBalance,
            BigDecimal monthlyIncome,
            BigDecimal monthlyExpenses,
            List<ConnectionView> connections,
            List<AccountView> accounts,
            List<TransactionView> latestTransactions
    ) {
    }

    public record FinancialInsights(
            BigDecimal availableCash,
            BigDecimal savingsRate,
            String riskLevel,
            List<String> recommendations,
            Map<String, BigDecimal> spendingByCategory
    ) {
    }
}
