package com.me.statementService.service;

import com.me.statementService.persistence.entity.Payroll;

import java.util.List;
import java.util.Optional;

public interface PayrollService {

    List<Payroll> getAllPayroll();

    Optional<Payroll> getPayrollById(Long id);
}
