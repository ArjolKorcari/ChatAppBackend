package com.chatApp.ChatApp.service;

import com.chatApp.ChatApp.common.Dto.ConversationListItem;
import com.chatApp.ChatApp.models.Conversation;
import com.chatApp.ChatApp.models.User;
import com.chatApp.ChatApp.repository.ConversationRepository;
import com.chatApp.ChatApp.repository.FriendshipRepository;
import com.chatApp.ChatApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    // -------------------------------
    // Get all conversations (admin/debug)
    // -------------------------------
    public List<Conversation> getAllConversations() {
        System.out.println("📥 Fetching all conversations");
        return conversationRepository.findAll();
    }

    // -------------------------------
    // Get conversations by userId
    // -------------------------------
    public List<Conversation> getConversationById(String id) {
        System.out.println("📥 Fetching conversations for userId: " + id);
        return conversationRepository.findBySenderIdOrUserId(id, id);
    }

    // -------------------------------
    // Create conversation safely
    // -------------------------------
    public Conversation createConversation(Conversation conversation) {

        String senderId = conversation.getSenderId();
        String userId = conversation.getUserId();

        System.out.println("➡️ Creating conversation between " + senderId + " and " + userId);

        List<Conversation> existing =
                conversationRepository.findConversationsBetween(senderId, userId);

        if (!existing.isEmpty()) {
            System.out.println("⚠️ Conversation already exists. Returning existing conversation.");
            return existing.get(0);
        }

        conversation.setId(UUID.randomUUID().toString());
        Conversation saved = conversationRepository.save(conversation);

        System.out.println("✅ New conversation created with id: " + saved.getId());
        return saved;
    }

    // -------------------------------
    // Get conversation list for UI
    // -------------------------------
    public List<ConversationListItem> getConversationList(Long userId) {

        System.out.println("========================================");
        System.out.println("➡️ getConversationList called");
        System.out.println("➡️ Input userId: " + userId);

        User user = userRepository.findById(userId).orElseThrow(() -> {
            System.out.println("❌ User NOT found with id: " + userId);
            return new RuntimeException("User not found");
        });

        System.out.println("✅ User found: id=" + user.getId()
                + ", email=" + user.getEmail());

        List<User> friends = friendshipRepository.findFriendsOfUser(userId);
        System.out.println("👥 Friends found: " + friends.size());

        List<ConversationListItem> result = new ArrayList<>();

        for (User friend : friends) {

            System.out.println("----------------------------------------");
            System.out.println("🔍 Checking friend:");
            System.out.println("➡️ Friend id: " + friend.getId());
            System.out.println("➡️ Friend name: " + friend.getFirstName() + " " + friend.getLastName());

            List<Conversation> conversations =
                    conversationRepository.findConversationsBetween(
                            user.getId().toString(),
                            friend.getId().toString()
                    );

            String conversationId = null;

            if (!conversations.isEmpty()) {
                conversationId = conversations.get(0).getId();
                System.out.println("💬 Conversation FOUND with id: " + conversationId);
            } else {
                System.out.println("➕ No conversation found");
            }

            result.add(new ConversationListItem(
                    friend.getId(),
                    friend.getFirstName() + " " + friend.getLastName(),
                    conversationId
            ));
        }

        System.out.println("========================================");
        System.out.println("✅ getConversationList finished");
        System.out.println("➡️ Total items returned: " + result.size());

        return result;
    }

    // -------------------------------
    // Delete conversation
    // -------------------------------
    public void deleteConversation(String id) {
        System.out.println("🗑️ Deleting conversation with id: " + id);
        conversationRepository.deleteById(id);
    }
}
