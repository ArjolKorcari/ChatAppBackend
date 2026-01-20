package com.chatApp.ChatApp.service;

import com.chatApp.ChatApp.models.Conversation;
import com.chatApp.ChatApp.models.User;
import com.chatApp.ChatApp.repository.ConversationRepository;
import com.chatApp.ChatApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ConversationRepository conversationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (userRepository.count() > 0) {
            System.out.println("Users already exist, skipping initialization");
            return;
        }

        List<User> users = List.of(
                createUser("Arjol", "Korcari"),
                createUser("Anxhelo", "Kermezi"),
                createUser("Antoneta", "Gjana"),
                createUser("Suada", "Elezaj")
        );

        userRepository.saveAll(users);

        // 🔁 Create conversations between ALL users
        for (int i = 0; i < users.size(); i++) {
            for (int j = i + 1; j < users.size(); j++) {

                User sender = users.get(i);
                User receiver = users.get(j);

                Conversation conversation = new Conversation(
                        UUID.randomUUID().toString(),
                        sender.getId().toString(),
                        receiver.getId().toString(),
                        receiver.getFirstName(),
                        sender.getFirstName()
                );

                conversationRepository.save(conversation);
            }
        }

        System.out.println("✅ 4 users & all conversations created");
    }

    private User createUser(String firstName, String lastName) {
        return new User(
                null,
                firstName,
                lastName,
                (firstName + "." + lastName + "@gmail.com").toLowerCase(),
                UUID.randomUUID().toString().substring(0, 10), // unique phone
                passwordEncoder.encode("12345678"),
                true,   // emailVerified
                null,   // verificationCode
                null    // verificationCodeExpiresAt
        );
    }
}
