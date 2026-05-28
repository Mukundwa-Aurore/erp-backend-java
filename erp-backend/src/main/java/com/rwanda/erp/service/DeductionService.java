package com.rwanda.erp.service;

import com.rwanda.erp.dto.DeductionRequest;
import com.rwanda.erp.entity.Deduction;
import com.rwanda.erp.exception.BadRequestException;
import com.rwanda.erp.exception.ResourceNotFoundException;
import com.rwanda.erp.repository.DeductionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeductionService {

    private final DeductionRepository deductionRepository;

    @Transactional
    public Deduction createDeduction(DeductionRequest request) {
        if (deductionRepository.existsByDeductionName(request.getDeductionName())) {
            throw new BadRequestException("Deduction with name " + request.getDeductionName() + " already exists");
        }

        Deduction deduction = Deduction.builder()
                .deductionName(request.getDeductionName())
                .percentage(BigDecimal.valueOf(request.getPercentage()))
                .build();

        return deductionRepository.save(deduction);
    }

    public List<Deduction> getAllDeductions() {
        return deductionRepository.findAll();
    }

    public Deduction getDeductionById(Long id) {
        return deductionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deduction not found with id: " + id));
    }

    public Deduction getDeductionByName(String name) {
        return deductionRepository.findByDeductionName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Deduction not found with name: " + name));
    }

    @Transactional
    public Deduction updateDeduction(Long id, DeductionRequest request) {
        Deduction deduction = getDeductionById(id);
        deduction.setDeductionName(request.getDeductionName());
        deduction.setPercentage(BigDecimal.valueOf(request.getPercentage()));
        return deductionRepository.save(deduction);
    }

    @Transactional
    public void deleteDeduction(Long id) {
        Deduction deduction = getDeductionById(id);
        deductionRepository.delete(deduction);
    }
}
