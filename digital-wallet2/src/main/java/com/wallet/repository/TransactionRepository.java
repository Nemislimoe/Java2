package com.wallet.repository;

import com.wallet.model.Account;
import com.wallet.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE t.fromAccount = :account OR t.toAccount = :account ORDER BY t.timestamp DESC")
    List<Transaction> findByAccount(@Param("account") Account account);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.fromAccount = :account AND t.type IN ('WITHDRAWAL','TRANSFER','FEE') AND t.timestamp BETWEEN :from AND :to AND t.status = 'COMPLETED'")
    BigDecimal sumOutgoingByAccountAndPeriod(@Param("account") Account account,
                                              @Param("from") LocalDateTime from,
                                              @Param("to") LocalDateTime to);

    @Query("SELECT t.category, COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.fromAccount = :account AND t.type IN ('WITHDRAWAL','TRANSFER') AND t.status = 'COMPLETED' GROUP BY t.category")
    List<Object[]> sumByCategory(@Param("account") Account account);

    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount = :account OR t.toAccount = :account) AND t.status = 'COMPLETED' ORDER BY t.amount DESC")
    List<Transaction> findLargestByAccount(@Param("account") Account account, Pageable pageable);

    @Query("SELECT AVG(t.amount) FROM Transaction t WHERE (t.fromAccount = :account OR t.toAccount = :account) AND t.status = 'COMPLETED'")
    BigDecimal avgByAccount(@Param("account") Account account);

    @Query("SELECT t FROM Transaction t WHERE t.fromAccount = :account AND t.status = 'COMPLETED' ORDER BY t.amount DESC")
    List<Transaction> findTop5ByAccount(@Param("account") Account account, Pageable pageable);

    List<Transaction> findByTimestampBetweenOrderByTimestampDesc(LocalDateTime from, LocalDateTime to);

    Page<Transaction> findAllByOrderByTimestampDesc(Pageable pageable);
}
