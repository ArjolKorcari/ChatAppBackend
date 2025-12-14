package com.chatApp.ChatApp.controller;

import com.chatApp.ChatApp.models.User;
import com.chatApp.ChatApp.service.FriendService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/friends")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService friendService;

    @PostMapping("/request")
    public void sendRequest(@RequestBody Map<String, Long> body) {
        friendService.sendFriendRequest(body.get("fromId"), body.get("toId"));
    }

    @PostMapping("/accept")
    public void acceptRequest(@RequestBody Map<String, Long> body) {
        friendService.acceptFriendRequest(body.get("userId"), body.get("requesterId"));
    }

    @PostMapping("/decline")
    public void declineRequest(@RequestBody Map<String, Long> body) {
        friendService.declineFriendRequest(body.get("userId"), body.get("requesterId"));
    }

    @PostMapping("/remove")
    public void removeFriend(@RequestBody Map<String, Long> body) {
        friendService.removeFriend(body.get("userId"), body.get("friendId"));
    }

    @GetMapping("/{userId}")
    public List<User> getFriends(@PathVariable Long userId) {
        return friendService.getFriends(userId);
    }

    @GetMapping("/requests/{userId}")
    public List<User> getRequests(@PathVariable Long userId) {
        return friendService.getFriendRequests(userId);
    }
}
