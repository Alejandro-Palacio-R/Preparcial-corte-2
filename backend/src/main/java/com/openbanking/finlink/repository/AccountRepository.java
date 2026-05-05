package com.openbanking.finlink.repository;

import com.openbanking.finlink.model.Account;
import com.openbanking.finlink.model.BankConnection;
import com.openbanking.finlink.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByBankConnectionOwnerOrderByNameAsc(User owner);
    List<Account> findByBankConnection(BankConnection bankConnection);
}
