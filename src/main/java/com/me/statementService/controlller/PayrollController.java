package com.me.statementService.controlller;

import com.lowagie.text.DocumentException;
import com.me.statementService.persistence.entity.Company;
import com.me.statementService.persistence.entity.Payroll;
import com.me.statementService.persistence.entity.User;
import com.me.statementService.persistence.repository.UserRepository;
import com.me.statementService.service.PayrollService;
import com.me.statementService.service.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/payroll")
@Slf4j
@RequiredArgsConstructor
public class PayrollController {

    private final PayrollService payrollService;
    private final PdfGeneratorService pdfGeneratorService;
    private final UserRepository userRepository;

    @GetMapping("/generate-and-upload-report")
    public ResponseEntity<String> generateAndUploadReport(@RequestParam("recipientEmail") String recipientEmail) {
        log.info("Received request to generate and upload payroll report for recipient: {}", recipientEmail);

        try {
            pdfGeneratorService.generatePdfFile("payroll-report", Map.of("employee", payrollService.getPayrollById(1l).get()), "payroll-report.pdf");
            return ResponseEntity.ok("Payroll report generated and uploaded successfully.");
        } catch (IOException | DocumentException e) {
            log.error("Error generating or uploading payroll report.", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error generating or uploading payroll report.");
        }
    }

    @GetMapping("/generate/{id}")
    public ResponseEntity<String> generate(@PathVariable Long id) {
        try {
            User user = userRepository.findById(id).get();

            log.info("Received request to generate and upload payroll report for recipient: {}", user.getEmail());

            Company company = Company.builder()
                    .companyName("CANDILEASING")
                    .logoUrl("https://logos-world.net/wp-content/uploads/2020/09/Google-Logo-1998-1999.jpg")
                    .id(1L)
                    .build();

            Payroll payroll = payrollService.getPayrollById(1L).get();

            pdfGeneratorService.generatePdf(user, company, payroll);
            return ResponseEntity.ok("Payroll report generated and uploaded successfully.");
        } catch (DocumentException e) {
            log.error("Error generating or uploading payroll report.", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error generating or uploading payroll report.");
        }
    }
}

