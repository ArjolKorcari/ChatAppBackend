package com.chatApp.ChatApp.service;

import com.chatApp.ChatApp.common.Dto.UserRegistrationRequest;
import com.chatApp.ChatApp.common.Dto.UserResponse;
import com.chatApp.ChatApp.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.chatApp.ChatApp.models.User;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public void registerUser(UserRegistrationRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        if (userRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new IllegalArgumentException("Phone number already exists");
        }

        String verificationCode = UUID.randomUUID().toString().substring(0, 6);

        User user = new User(
                null,
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phoneNumber(),
                passwordEncoder.encode(request.password()),
                false,
                verificationCode,
                LocalDateTime.now().plusMinutes(5) // ✅ EXPIRES IN 5 MINUTES
        );

        userRepository.save(user);

        emailService.sendVerificationEmail(
                user.getEmail(),
                verificationCode
        );
    }


    public UserResponse verifyEmail(String email, String code) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.isEmailVerified()) {
            throw new IllegalStateException("Email already verified");
        }

        if (!code.equals(user.getVerificationCode())) {
            throw new IllegalArgumentException("Invalid verification code");
        }

        // ⏱️ CHECK EXPIRATION
        if (user.getVerificationCodeExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Verification code has expired");
        }

        user.setEmailVerified(true);
        user.setVerificationCode(null);
        user.setVerificationCodeExpiresAt(null);

        User saved = userRepository.save(user);

        return new UserResponse(
                saved.getId(),
                saved.getFirstName(),
                saved.getLastName(),
                saved.getEmail(),
                saved.getPhoneNumber()
        );
    }


    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                // only include verified users
                .filter(User::isEmailVerified)
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail(),
                        user.getPhoneNumber()
                ))
                .toList();
    }

}

