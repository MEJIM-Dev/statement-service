package com.me.statementService.service;

import com.lowagie.text.DocumentException;
import com.me.statementService.persistence.entity.Company;
import com.me.statementService.persistence.entity.Payroll;
import com.me.statementService.persistence.entity.User;

import java.io.IOException;
import java.util.Map;

public interface PdfGeneratorService {

    String generatePdf(User user, Company company, Payroll payroll);

    String generatePdfFile(String templateName, Map<String, Object> data, String fileName) throws IOException, DocumentException;
}
