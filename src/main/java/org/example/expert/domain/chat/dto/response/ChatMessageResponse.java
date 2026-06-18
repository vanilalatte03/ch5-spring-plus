package org.example.expert.domain.chat.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.expert.domain.chat.entity.ChatMessage;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ChatMessageResponse {

    private Long id;
    private Long roomId;
    private String senderName;
    private String content;
    private LocalDateTime createdAt;

    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getChatRoom().getId(),
                message.getSenderName(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}
