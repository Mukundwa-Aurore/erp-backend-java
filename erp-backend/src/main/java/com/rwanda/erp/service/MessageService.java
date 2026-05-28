package com.rwanda.erp.service;

import com.rwanda.erp.entity.Message;
import com.rwanda.erp.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    public List<Message> getMyMessages(Long employeeId) {
        return messageRepository.findByEmployeeIdOrderBySentAtDesc(employeeId);
    }

    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }
}
