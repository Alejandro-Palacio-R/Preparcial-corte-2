package com.openbanking.finlink.service;

import com.openbanking.finlink.model.Account;
import com.openbanking.finlink.model.BankConnection;
import com.openbanking.finlink.model.Transaction;
import com.openbanking.finlink.model.User;
import com.openbanking.finlink.repository.AccountRepository;
import com.openbanking.finlink.repository.BankConnectionRepository;
import com.openbanking.finlink.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemoPortfolioService {
    private static final List<String> ALLOWED_BANKS = List.of(
            "Bancolombia",
            "Nequi",
            "Davivienda",
            "Banco de Bogota",
            "RappiPay",
            "BBVA",
            "Banco Popular"
    );

    private static final List<TransactionTemplate> TRANSACTION_TEMPLATES = List.of(
            new TransactionTemplate("Nomina mensual", "INCOME", true),
            new TransactionTemplate("Transferencia recibida", "TRANSFER", true),
            new TransactionTemplate("Venta de productos", "INCOME", true),
            new TransactionTemplate("Supermercado", "FOOD", false),
            new TransactionTemplate("Pago servicios", "UTILITIES", false),
            new TransactionTemplate("Transporte", "MOBILITY", false),
            new TransactionTemplate("Compra online", "SHOPPING", false),
            new TransactionTemplate("Ahorro programado", "SAVINGS", false)
    );

    private final BankConnectionRepository connectionRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public DemoPortfolioService(
            BankConnectionRepository connectionRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this.connectionRepository = connectionRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void addBank(User user, String institutionName, String accessKey) {
        String normalizedInstitution = normalizeInstitution(institutionName);
        if (connectionRepository.existsByOwnerAndInstitutionNameIgnoreCase(user, normalizedInstitution)) {
            throw new IllegalArgumentException("Este banco ya esta conectado a tu cuenta");
        }

        BankConnection connection = connectionRepository.save(new BankConnection(
                user,
                normalizedInstitution,
                accessKey,
                "CO",
                "CONNECTED",
                LocalDate.now()
        ));

        Account account = accountRepository.save(new Account(
                connection,
                accountName(normalizedInstitution),
                accountType(normalizedInstitution),
                "COP",
                randomMoney(450_000, 9_500_000)
        ));

        transactionRepository.saveAll(randomTransactions(account));
    }

    private String normalizeInstitution(String institutionName) {
        return ALLOWED_BANKS.stream()
                .filter(bank -> bank.equalsIgnoreCase(institutionName.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Selecciona un banco valido"));
    }

    private String accountName(String institutionName) {
        if ("Nequi".equals(institutionName) || "RappiPay".equals(institutionName)) {
            return "Cuenta Digital";
        }
        return "Cuenta Principal";
    }

    private String accountType(String institutionName) {
        if ("Nequi".equals(institutionName) || "RappiPay".equals(institutionName)) {
            return "WALLET";
        }
        return "CHECKING";
    }

    private List<Transaction> randomTransactions(Account account) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int count = random.nextInt(1, 4);
        return random.ints(0, TRANSACTION_TEMPLATES.size())
                .distinct()
                .limit(count)
                .mapToObj(index -> tx(account, TRANSACTION_TEMPLATES.get(index), random.nextInt(1, 15)))
                .toList();
    }

    private Transaction tx(Account account, TransactionTemplate template, int daysAgo) {
        BigDecimal amount = randomMoney(35_000, template.income() ? 4_800_000 : 950_000);
        if (!template.income()) {
            amount = amount.negate();
        }
        return new Transaction(account, template.description(), template.category(), amount, LocalDate.now().minusDays(daysAgo));
    }

    private BigDecimal randomMoney(int min, int max) {
        int value = ThreadLocalRandom.current().nextInt(min / 1_000, (max / 1_000) + 1) * 1_000;
        return BigDecimal.valueOf(value);
    }

    private record TransactionTemplate(String description, String category, boolean income) {
    }
}
