package com.chatApp.ChatApp.service;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendVerificationEmail(String email, String code) {

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(email);
            helper.setSubject("Verify your ChatApp account");
            helper.setText(buildEmail(code), true);

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new IllegalStateException("Failed to send verification email");
        }
    }

    private String buildEmail(String code) {
        return """
        <div style="font-family: Arial, sans-serif; padding: 20px;">
            <h2>🔐 Email Verification</h2>
            <p>Thank you for registering in <b>ChatApp</b>.</p>
            <p>Your verification code is:</p>
            <h1 style="color: #4CAF50;">%s</h1>
            <p><b>This code will expire in 5 minutes.</b></p>
            <br/>
            <p>— ChatApp Team</p>
        </div>
    """.formatted(code);
    }

}
