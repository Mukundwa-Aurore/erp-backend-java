package com.rwanda.erp.repository;

import com.rwanda.erp.entity.Payslip;
import com.rwanda.erp.entity.Payslip.PayslipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {
    List<Payslip> findByEmployeeId(Long employeeId);
    Optional<Payslip> findByEmployeeIdAndMonthAndYear(Long employeeId, Integer month, Integer year);
    boolean existsByEmployeeIdAndMonthAndYear(Long employeeId, Integer month, Integer year);
    List<Payslip> findByMonthAndYear(Integer month, Integer year);
    List<Payslip> findByStatus(PayslipStatus status);
    List<Payslip> findByEmployeeIdAndStatus(Long employeeId, PayslipStatus status);
}
