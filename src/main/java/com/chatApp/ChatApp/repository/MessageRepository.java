package com.chatApp.ChatApp.repository;

import com.chatApp.ChatApp.models.Conversation;
import com.chatApp.ChatApp.models.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, String> {
    List<Message> findByConversation(Conversation conversation);

    @Query("""
SELECT m FROM Message m
WHERE m.conversation.id = :conversationId
AND m.senderId <> :userId
AND m.seen = false
""")
    List<Message> findUnseenMessages(
            @Param("conversationId") String conversationId,
            @Param("userId") String userId
    );

}
