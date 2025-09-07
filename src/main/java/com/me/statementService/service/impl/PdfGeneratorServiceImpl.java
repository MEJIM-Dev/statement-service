package com.me.statementService.service.impl;

import com.lowagie.text.DocumentException;
import com.me.statementService.config.messaging.CustomRabbitProducer;
import com.me.statementService.model.request.MailRequest;
import com.me.statementService.persistence.entity.Company;
import com.me.statementService.persistence.entity.Payroll;
import com.me.statementService.persistence.entity.User;
import com.me.statementService.service.EmailSenderService;
import com.me.statementService.service.MediaService;
import com.me.statementService.service.PdfGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.w3c.tidy.Tidy;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PdfGeneratorServiceImpl implements PdfGeneratorService {

    private static final String UTF_8 = "UTF-8";

    @Value("${file.payroll-pdf-upload-dir}")
    private String pdfDirectory;

    @Value("${template.payroll-pdf}")
    private String payrollPdfTemplate;

    @Value("${template.payroll-email}")
    private String payrollEmailTemplate;

    @Value("${app.mail.noreply}")
    private String companyEmail;

    private final SpringTemplateEngine templateEngine;
    private final MediaService mediaService;
    private final EmailSenderService emailSenderService;
    private final CustomRabbitProducer customRabbitProducer;

    @Override
    public String generatePdf(User user, Company company, Payroll payroll){
        Map<String, Object> data = new HashMap<>();

        Map<String, Object> companyObject = new HashMap<>();
        companyObject.put("name", company.getCompanyName());
        companyObject.put("logo", company.getLogoUrl());

        data.put("company", companyObject);

        Map<String, Object> userObject = new HashMap<>();
        userObject.put("name", user.getFirstName());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        String formattedPaymentDate = payroll.getPaymentDate().format(formatter);
        BigDecimal formattedMonthlySalary = BigDecimal.valueOf(payroll.getMonthlySalary()).setScale(2, RoundingMode.UNNECESSARY);
        userObject.put("paymentDate", formattedPaymentDate);
        userObject.put("monthlySalary", formattedMonthlySalary);

        data.put("employee", userObject);

        long currentTimeMillis = System.currentTimeMillis();
        String pdfFileName = String.format("%s%s", currentTimeMillis, ".pdf");

        try {
//            String pdfUrl = generatePdfFile(payrollPdfTemplate, data, pdfFileName);
            String pdfUrl = "https://images.template.net/323495/payroll-slip-template-7itp4.jpg";
            generatePdfFile(payrollPdfTemplate, data, pdfFileName);

            MailRequest mailRequest = new MailRequest();
            mailRequest.setFrom(companyEmail);
            String[] toEmail = new String[1];
            toEmail[0] = user.getEmail();
            mailRequest.setTo(toEmail);
            mailRequest.setSubject("Your Monthly Payroll Statement");
            mailRequest.setTemplateName(payrollEmailTemplate);
            mailRequest.setHasUrlLocation(true);
            mailRequest.setHasAttachment(true);
            mailRequest.setUrl(pdfUrl);
            mailRequest.setAttachmentFileName(pdfFileName);
            mailRequest.setAttachmentContentType("application/pdf");
            mailRequest.setMessageMap(data);
            mailRequest.setLocale(new Locale("en", "US"));
//            customRabbitProducer.sendEmail(mailRequest);


            byte[] pdfBytes = generatePdfFileReturnBytes(payrollPdfTemplate, data, pdfFileName);
//            MailRequest mailRequest = new MailRequest();
            mailRequest.setFrom(companyEmail);
//            String[] toEmail = new String[1];
            toEmail[0] = user.getEmail();
            mailRequest.setTo(toEmail);
            mailRequest.setSubject("Your Monthly Payroll Statement");
            mailRequest.setTemplateName(payrollEmailTemplate);
            mailRequest.setHasUrlLocation(false);
            mailRequest.setHasAttachment(true);
            mailRequest.setAttachmentBytes(pdfBytes);
            mailRequest.setAttachmentFileName(pdfFileName);
            mailRequest.setDescription("Your Monthly Payroll Statement");
            mailRequest.setAttachmentContentType("application/pdf");
            mailRequest.setMessageMap(data);
            mailRequest.setLocale(new Locale("en", "US"));
            customRabbitProducer.sendEmail(mailRequest);
//            emailSenderService.sendEmailWithAttachmentUrl(user.getEmail(), );
        } catch (Exception e){
            e.printStackTrace();
        }

        return pdfFileName;
    }

    @Override
    public String generatePdfFile(String templateName, Map<String, Object> data, String fileName) throws IOException, DocumentException {
        Context context = new Context();
        context.setVariables(data);

        String htmlContent = templateEngine.process(templateName, context);
        String xHtml = convertToXhtml(htmlContent);

        String filePrefix = fileName.lastIndexOf('.') > 0 ? fileName.substring(0, fileName.lastIndexOf('.')) : fileName;
        File tempPdfFile = File.createTempFile(filePrefix, ".pdf");
        FileOutputStream fileStream = null;
        try {
            fileStream = new FileOutputStream(tempPdfFile);

            ITextRenderer pdfRenderer = new ITextRenderer();
            pdfRenderer.setDocumentFromString(xHtml);
            pdfRenderer.layout();
            pdfRenderer.createPDF(fileStream, true);
        } finally {
            if (fileStream != null) {
                fileStream.close();
            }
        }

        try {
            String uploadedFileRemotely = mediaService.uploadFileRemotely(tempPdfFile, pdfDirectory, fileName, true);
            log.info("PDF file uploaded successfully: {}", fileName);
            if (tempPdfFile.exists()) {
                tempPdfFile.delete();
            }
            return uploadedFileRemotely;
        } finally {
            if (tempPdfFile.exists()) {
                tempPdfFile.delete();
            }
        }
    }

    public byte[] generatePdfFileReturnBytes(String templateName, Map<String, Object> data, String fileName) throws IOException, DocumentException {
        Context context = new Context();
        context.setVariables(data);

        String htmlContent = templateEngine.process(templateName, context);
        String xHtml = convertToXhtml(htmlContent);

        byte[] pdfBytes;
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ITextRenderer pdfRenderer = new ITextRenderer();
            pdfRenderer.setDocumentFromString(xHtml);
            pdfRenderer.layout();
            pdfRenderer.createPDF(outputStream, true);
            pdfBytes = outputStream.toByteArray();
        }

        // Define the file path for the local file system.
        File tempPdfFile = new File("./generated-pdfs/" + fileName);

        // Ensure the directory exists
        if (!tempPdfFile.getParentFile().exists()) {
            tempPdfFile.getParentFile().mkdirs();
        }

        // Write the PDF bytes to the file
        try (FileOutputStream fos = new FileOutputStream(tempPdfFile)) {
            fos.write(pdfBytes);
        } catch (IOException e) {
            log.error("Error writing PDF file to disk: {}", e.getMessage());
            throw e;
        }

        log.info("PDF file saved locally to: {}", tempPdfFile.getAbsolutePath());
        return pdfBytes;
    }

    private String convertToXhtml(String html) throws UnsupportedEncodingException {
        Tidy tidy = new Tidy();
        tidy.setInputEncoding(UTF_8);
        tidy.setOutputEncoding(UTF_8);
        tidy.setXHTML(true);
        ByteArrayInputStream inputStream = new ByteArrayInputStream(html.getBytes(UTF_8));
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        tidy.parseDOM(inputStream, outputStream);
        return outputStream.toString(UTF_8);
    }
}
