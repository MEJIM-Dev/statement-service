package com.me.statementService.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamSource;
import org.springframework.core.io.UrlResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.net.MalformedURLException;
import java.net.URL;

@Service
@RequiredArgsConstructor
public class EmailSenderService {

    private final JavaMailSender mailSender;

    public void sendEmailWithAttachment(String to, String subject, String body, byte[] attachment, String fileName) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom("your-email@example.com");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body);

        helper.addAttachment(fileName, new ByteArrayResource(attachment));

        mailSender.send(message);
    }

    public void sendEmailWithAttachmentUrl(String to, String subject, String body, String attachmentUrl, String attachmentFileName, String attachmentContentType) throws MessagingException, MalformedURLException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom("your-email@example.com");
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body);

        URL url = new URL(attachmentUrl);
        UrlResource urlResource = new UrlResource(url);
        helper.addAttachment(attachmentFileName, urlResource, attachmentContentType);

        mailSender.send(message);
    }
}

