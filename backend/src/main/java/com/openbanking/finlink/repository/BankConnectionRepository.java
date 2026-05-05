package com.openbanking.finlink.repository;

import com.openbanking.finlink.model.BankConnection;
import com.openbanking.finlink.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankConnectionRepository extends JpaRepository<BankConnection, Long> {
    List<BankConnection> findByOwnerOrderByInstitutionNameAsc(User owner);
    Optional<BankConnection> findByIdAndOwner(Long id, User owner);
    boolean existsByOwner(User owner);
    boolean existsByOwnerAndInstitutionNameIgnoreCase(User owner, String institutionName);
}
