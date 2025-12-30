package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Integer> {
    java.util.List<TransactionEntity> findByStatus(String status);

    default BigDecimal sumCompletedAmounts() {
        return findByStatus("completed").stream().map(t -> t.getAmount() == null ? BigDecimal.ZERO : t.getAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
