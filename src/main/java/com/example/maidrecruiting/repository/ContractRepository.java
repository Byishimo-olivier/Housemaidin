package com.example.maidrecruiting.repository;

import com.example.maidrecruiting.domain.Contract;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContractRepository extends JpaRepository<Contract, Integer> {
}
