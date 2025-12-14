package com.chatApp.ChatApp.service;

import com.chatApp.ChatApp.models.Friendship;
import com.chatApp.ChatApp.models.FriendshipStatus;
import com.chatApp.ChatApp.models.User;
import com.chatApp.ChatApp.repository.FriendshipRepository;
import com.chatApp.ChatApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    public void sendFriendRequest(Long fromId, Long toId) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("You cannot add yourself.");
        }

        User from = userRepository.findById(fromId).orElseThrow();
        User to = userRepository.findById(toId).orElseThrow();

        // prevent duplicate requests or friendships
        boolean alreadyExists =
                friendshipRepository.existsByUser1AndUser2(from, to) ||
                        friendshipRepository.existsByUser2AndUser1(from, to);

        if (alreadyExists) return;

        Friendship friendship = new Friendship();
        friendship.setUser1(from);
        friendship.setUser2(to);
        friendship.setStatus(FriendshipStatus.PENDING);

        friendshipRepository.save(friendship);
    }

    public void acceptFriendRequest(Long userId, Long requesterId) {
        User user = userRepository.findById(userId).orElseThrow();
        User requester = userRepository.findById(requesterId).orElseThrow();

        List<Friendship> requests =
                friendshipRepository.findByUser2AndStatus(user, FriendshipStatus.PENDING);

        Friendship request = requests.stream()
                .filter(r -> r.getUser1().equals(requester))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Friend request not found"));

        request.setStatus(FriendshipStatus.ACCEPTED);
        friendshipRepository.save(request);
    }

    public void declineFriendRequest(Long userId, Long requesterId) {
        User user = userRepository.findById(userId).orElseThrow();
        User requester = userRepository.findById(requesterId).orElseThrow();

        List<Friendship> requests =
                friendshipRepository.findByUser2AndStatus(user, FriendshipStatus.PENDING);

        Friendship request = requests.stream()
                .filter(r -> r.getUser1().equals(requester))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Friend request not found"));

        request.setStatus(FriendshipStatus.DECLINED);
        friendshipRepository.save(request);
    }

    public void removeFriend(Long userId, Long friendId) {
        User user1 = userRepository.findById(userId).orElseThrow();
        User user2 = userRepository.findById(friendId).orElseThrow();

        // any row where user1-user2 or user2-user1
        List<Friendship> all = friendshipRepository.findByUser1OrUser2(user1, user1);

        all.stream()
                .filter(f ->
                        (f.getUser1().equals(user1) && f.getUser2().equals(user2)) ||
                                (f.getUser1().equals(user2) && f.getUser2().equals(user1)))
                .forEach(friendshipRepository::delete);
    }

    public List<User> getFriends(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();

        return friendshipRepository.findByUser1OrUser2(user, user)
                .stream()
                .filter(f -> f.getStatus() == FriendshipStatus.ACCEPTED)
                .map(f -> f.getUser1().equals(user) ? f.getUser2() : f.getUser1())
                .toList();
    }

    public List<User> getFriendRequests(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();

        return friendshipRepository.findByUser2AndStatus(user, FriendshipStatus.PENDING)
                .stream()
                .map(Friendship::getUser1)
                .toList();
    }
}
