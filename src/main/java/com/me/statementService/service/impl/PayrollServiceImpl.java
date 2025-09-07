package com.me.statementService.service.impl;

import com.me.statementService.persistence.entity.Payroll;
import com.me.statementService.persistence.repository.PayrollRepository;
import com.me.statementService.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PayrollServiceImpl implements PayrollService {

    private final PayrollRepository payrollRepository;

    @Override
    public List<Payroll> getAllPayroll() {
        return payrollRepository.findAll();
    }

    @Override
    public Optional<Payroll> getPayrollById(Long id) {
        return payrollRepository.findById(id);
    }
}
