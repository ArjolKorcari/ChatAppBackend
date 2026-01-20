package com.chatApp.ChatApp.service;

import org.springframework.stereotype.Service;

@Service
public class EmailService {

    public void sendVerificationEmail(String email, String code) {
        System.out.println("📧 Verification email sent to " + email);
        System.out.println("Verification code: " + code);
    }
}
