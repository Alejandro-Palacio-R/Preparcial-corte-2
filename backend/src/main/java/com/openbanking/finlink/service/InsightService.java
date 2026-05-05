package com.openbanking.finlink.service;

import com.openbanking.finlink.dto.FinanceDtos.FinancialInsights;
import com.openbanking.finlink.model.Transaction;
import com.openbanking.finlink.model.User;
import com.openbanking.finlink.repository.AccountRepository;
import com.openbanking.finlink.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InsightService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public InsightService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public FinancialInsights getInsights(User user) {
        List<Transaction> transactions = transactionRepository.findByAccountBankConnectionOwner(user);
        BigDecimal cash = accountRepository.findByBankConnectionOwnerOrderByNameAsc(user).stream()
                .map(account -> account.getBalance())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal income = transactions.stream()
                .map(Transaction::getAmount)
                .filter(amount -> amount.signum() > 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expenses = transactions.stream()
                .map(Transaction::getAmount)
                .filter(amount -> amount.signum() < 0)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .abs();
        BigDecimal savingsRate = income.signum() == 0
                ? BigDecimal.ZERO
                : income.subtract(expenses).multiply(new BigDecimal("100")).divide(income, 2, RoundingMode.HALF_UP);

        Map<String, BigDecimal> spending = new LinkedHashMap<>();
        transactions.stream()
                .filter(transaction -> transaction.getAmount().signum() < 0)
                .forEach(transaction -> spending.merge(
                        transaction.getCategory(),
                        transaction.getAmount().abs(),
                        BigDecimal::add));

        String riskLevel = savingsRate.compareTo(new BigDecimal("15")) >= 0 ? "BAJO" :
                savingsRate.compareTo(BigDecimal.ZERO) >= 0 ? "MEDIO" : "ALTO";

        return new FinancialInsights(
                cash,
                savingsRate,
                riskLevel,
                buildRecommendations(savingsRate, spending),
                spending
        );
    }

    private List<String> buildRecommendations(BigDecimal savingsRate, Map<String, BigDecimal> spending) {
        String topCategory = spending.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("GASTOS");

        if (savingsRate.compareTo(BigDecimal.ZERO) < 0) {
            return List.of(
                    "Tus gastos superan tus ingresos del periodo.",
                    "Revisa la categoria " + topCategory + " y define un limite semanal.",
                    "Activa alertas de saldo para evitar sobregiros."
            );
        }

        return List.of(
                "Mantienes flujo positivo; automatiza un ahorro minimo del 15%.",
                "Consolida tus cuentas conectadas para ver liquidez real diariamente.",
                "Monitorea la categoria " + topCategory + " porque concentra el mayor gasto."
        );
    }
}
