package com.rwanda.erp.repository;

import com.rwanda.erp.entity.Employment;
import com.rwanda.erp.entity.Employment.EmploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EmploymentRepository extends JpaRepository<Employment, Long> {
    Optional<Employment> findByEmployeeId(String employeeId);
    List<Employment> findByStatus(EmploymentStatus status);
    boolean existsByEmployeeId(String employeeId);
}
