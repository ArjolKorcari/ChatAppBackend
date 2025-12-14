package com.chatApp.ChatApp.repository;


import com.chatApp.ChatApp.models.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, String> {

    List<Conversation> findByUserId(String userId);
    List<Conversation> findBySenderId(String senderId);

    List<Conversation> findBySenderIdOrUserId(String senderId, String userId);

    @Query("""
    SELECT c FROM Conversation c
    WHERE (c.senderId = :user1 AND c.userId = :user2)
       OR (c.senderId = :user2 AND c.userId = :user1)
""")
    Optional<Conversation> findConversationBetween(
            @Param("user1") String user1,
            @Param("user2") String user2
    );


}
