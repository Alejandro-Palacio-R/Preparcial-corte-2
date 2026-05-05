package com.openbanking.finlink.service;

import com.openbanking.finlink.dto.FinanceDtos.AccountView;
import com.openbanking.finlink.dto.FinanceDtos.AddBankRequest;
import com.openbanking.finlink.dto.FinanceDtos.AggregationSummary;
import com.openbanking.finlink.dto.FinanceDtos.ConnectionView;
import com.openbanking.finlink.dto.FinanceDtos.TransactionView;
import com.openbanking.finlink.model.Account;
import com.openbanking.finlink.model.BankConnection;
import com.openbanking.finlink.model.Transaction;
import com.openbanking.finlink.model.User;
import com.openbanking.finlink.repository.AccountRepository;
import com.openbanking.finlink.repository.BankConnectionRepository;
import com.openbanking.finlink.repository.TransactionRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AggregationService {
    private final BankConnectionRepository connectionRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final DemoPortfolioService demoPortfolioService;

    public AggregationService(
            BankConnectionRepository connectionRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            DemoPortfolioService demoPortfolioService
    ) {
        this.connectionRepository = connectionRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.demoPortfolioService = demoPortfolioService;
    }

    @Transactional
    public AggregationSummary getSummary(User user) {
        List<AccountView> accounts = accountRepository.findByBankConnectionOwnerOrderByNameAsc(user).stream()
                .map(account -> new AccountView(
                        account.getId(),
                        account.getBankConnection().getId(),
                        account.getBankConnection().getInstitutionName(),
                        account.getName(),
                        account.getType(),
                        account.getCurrency(),
                        account.getBalance()))
                .toList();

        List<Transaction> transactions = transactionRepository.findByAccountBankConnectionOwner(user);
        BigDecimal income = sum(transactions.stream()
                .filter(transaction -> transaction.getAmount().signum() > 0)
                .map(Transaction::getAmount)
                .toList());
        BigDecimal expenses = sum(transactions.stream()
                .filter(transaction -> transaction.getAmount().signum() < 0)
                .map(Transaction::getAmount)
                .toList()).abs();

        return new AggregationSummary(
                sum(accounts.stream().map(AccountView::balance).toList()),
                income,
                expenses,
                getConnections(user),
                accounts,
                transactionRepository.findTop10ByAccountBankConnectionOwnerOrderByOccurredAtDesc(user).stream()
                        .map(this::toTransactionView)
                        .toList()
        );
    }

    @Transactional
    public List<ConnectionView> getConnections(User user) {
        return connectionRepository.findByOwnerOrderByInstitutionNameAsc(user).stream()
                .map(connection -> new ConnectionView(
                        connection.getId(),
                        connection.getInstitutionName(),
                        connection.getCountry(),
                        connection.getStatus(),
                        connection.getLastSyncedAt()))
                .toList();
    }

    @Transactional
    public AggregationSummary addBank(User user, AddBankRequest request) {
        demoPortfolioService.addBank(user, request.institutionName(), request.accessKey());
        return getSummary(user);
    }

    @Transactional
    public AggregationSummary removeBank(User user, Long connectionId) {
        BankConnection connection = connectionRepository.findByIdAndOwner(connectionId, user)
                .orElseThrow(() -> new IllegalArgumentException("Banco no encontrado para este usuario"));
        List<Account> accounts = accountRepository.findByBankConnection(connection);
        if (!accounts.isEmpty()) {
            transactionRepository.deleteByAccountIn(accounts);
            accountRepository.deleteAll(accounts);
        }
        connectionRepository.delete(connection);
        return getSummary(user);
    }

    private TransactionView toTransactionView(Transaction transaction) {
        return new TransactionView(
                transaction.getId(),
                transaction.getAccount().getBankConnection().getInstitutionName(),
                transaction.getAccount().getName(),
                transaction.getDescription(),
                transaction.getCategory(),
                transaction.getAmount(),
                transaction.getOccurredAt());
    }

    private BigDecimal sum(List<BigDecimal> values) {
        return values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
