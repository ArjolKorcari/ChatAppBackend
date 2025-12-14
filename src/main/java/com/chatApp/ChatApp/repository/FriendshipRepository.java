package com.chatApp.ChatApp.repository;

import com.chatApp.ChatApp.models.Friendship;
import com.chatApp.ChatApp.models.FriendshipStatus;
import com.chatApp.ChatApp.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, String> {

    boolean existsByUser1AndUser2(User user1, User user2);
    boolean existsByUser2AndUser1(User user2, User user1);

    List<Friendship> findByUser1OrUser2(User u1, User u2);

    List<Friendship> findByUser2AndStatus(User user2, FriendshipStatus status);
    List<Friendship> findByUser1AndStatus(User user1, FriendshipStatus status);

    // ⭐ NEW QUERY (no CASE → Hibernate 6 compatible)
    @Query("""
        SELECT u FROM User u
        WHERE u.id IN (
            SELECT f.user2.id FROM Friendship f 
            WHERE f.user1.id = :userId AND f.status = 'ACCEPTED'
            UNION
            SELECT f.user1.id FROM Friendship f 
            WHERE f.user2.id = :userId AND f.status = 'ACCEPTED'
        )
    """)
    List<User> findFriendsOfUser(Long userId);
}
