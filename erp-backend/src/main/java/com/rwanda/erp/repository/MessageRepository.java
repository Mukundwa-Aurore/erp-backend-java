package com.rwanda.erp.repository;

import com.rwanda.erp.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByEmployeeId(Long employeeId);
    List<Message> findByEmployeeIdOrderBySentAtDesc(Long employeeId);
}
