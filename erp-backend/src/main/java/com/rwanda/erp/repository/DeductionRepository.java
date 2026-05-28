package com.rwanda.erp.repository;

import com.rwanda.erp.entity.Deduction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DeductionRepository extends JpaRepository<Deduction, Long> {
    Optional<Deduction> findByDeductionName(String deductionName);
    boolean existsByDeductionName(String deductionName);
}
