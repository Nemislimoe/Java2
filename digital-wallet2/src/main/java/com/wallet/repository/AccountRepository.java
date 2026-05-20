package com.wallet.repository;

import com.wallet.model.Account;
import com.wallet.model.User;
import com.wallet.model.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByUser(User user);
    List<Account> findByUserAndStatus(User user, AccountStatus status);

    @Query("SELECT a FROM Account a WHERE a.type = 'SAVINGS' AND a.status = 'ACTIVE'")
    List<Account> findAllActiveSavingsAccounts();

    @Query("SELECT a FROM Account a WHERE a.status = 'ACTIVE'")
    List<Account> findAllActiveAccounts();
}
