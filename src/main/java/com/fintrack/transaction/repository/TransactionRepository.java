package com.fintrack.transaction.repository;

import com.fintrack.common.enums.TransactionType;
import com.fintrack.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountId(Long accountId);

    List<Transaction> findByCategoryId(Long categoryId);

    @Query("""
            SELECT t FROM Transaction t
            WHERE (:accountId IS NULL OR t.account.id = :accountId)
              AND (:categoryId IS NULL OR t.category.id = :categoryId)
              AND (:type IS NULL OR t.type = :type)
              AND (:startDate IS NULL OR t.date >= :startDate)
              AND (:endDate IS NULL OR t.date <= :endDate)
            ORDER BY t.date DESC, t.id DESC
            """)
    List<Transaction> search(@Param("accountId") Long accountId,
                             @Param("categoryId") Long categoryId,
                             @Param("type") TransactionType type,
                             @Param("startDate") LocalDate startDate,
                             @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT COALESCE(SUM(CASE WHEN t.type = com.fintrack.common.enums.TransactionType.INCOME
                                     THEN t.amount ELSE -t.amount END), 0)
            FROM Transaction t
            WHERE t.account.id = :accountId
            """)
    BigDecimal sumNetAmountByAccountId(@Param("accountId") Long accountId);
}
