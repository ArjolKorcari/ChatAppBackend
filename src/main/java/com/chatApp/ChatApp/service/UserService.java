package com.chatApp.ChatApp.service;

import com.chatApp.ChatApp.common.Dto.UserRegistrationRequest;
import com.chatApp.ChatApp.common.Dto.UserResponse;
import com.chatApp.ChatApp.models.User;
import com.chatApp.ChatApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    /**
     * STEP 1: Register user (email not verified yet)
     */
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
                verificationCode
        );

        userRepository.save(user);

        emailService.sendVerificationEmail(
                user.getEmail(),
                verificationCode
        );
    }

    /**
     * STEP 2: Verify email
     */
    public UserResponse verifyEmail(String email, String code) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.getVerificationCode().equals(code)) {
            throw new IllegalArgumentException("Invalid verification code");
        }

        user.setEmailVerified(true);
        user.setVerificationCode(null);

        User saved = userRepository.save(user);

        return new UserResponse(
                saved.getId(),
                saved.getFirstName(),
                saved.getLastName(),
                saved.getEmail(),
                saved.getPhoneNumber()
        );
    }

    /**
     * Get all users (only verified ones)
     */
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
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
