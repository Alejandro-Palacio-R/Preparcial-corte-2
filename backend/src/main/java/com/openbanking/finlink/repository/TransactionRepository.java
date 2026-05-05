package com.openbanking.finlink.repository;

import com.openbanking.finlink.model.Account;
import com.openbanking.finlink.model.Transaction;
import com.openbanking.finlink.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountBankConnectionOwner(User owner);
    List<Transaction> findTop10ByAccountBankConnectionOwnerOrderByOccurredAtDesc(User owner);
    void deleteByAccountIn(List<Account> accounts);
}
