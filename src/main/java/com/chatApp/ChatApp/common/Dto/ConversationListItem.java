package com.chatApp.ChatApp.common.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ConversationListItem {
    private Long friendId;
    private String friendName;
    private String conversationId;
}
