package org.example.expert.domain.chat.service;

import lombok.RequiredArgsConstructor;
import org.example.expert.domain.chat.dto.request.ChatMessageSendRequest;
import org.example.expert.domain.chat.dto.response.ChatMessageResponse;
import org.example.expert.domain.chat.entity.ChatMessage;
import org.example.expert.domain.chat.entity.ChatRoom;
import org.example.expert.domain.chat.repository.ChatMessageRepository;
import org.example.expert.domain.chat.repository.ChatRoomRepository;
import org.example.expert.domain.common.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatMessageService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;

    @Transactional
    public ChatMessageResponse saveMessage(ChatMessageSendRequest request) {
        ChatRoom chatRoom = chatRoomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new InvalidRequestException("Chat room not found"));

        ChatMessage chatMessage = new ChatMessage(
                chatRoom,
                request.getSenderName(),
                request.getContent()
        );

        ChatMessage savedMessage = chatMessageRepository.save(chatMessage);

        return ChatMessageResponse.from(savedMessage);
    }

    public List<ChatMessageResponse> getRecentMessages(Long roomId, int size) {
        Pageable pageable = PageRequest.of(0, normalizeSize(size));

        List<ChatMessage> messages = new ArrayList<>(
                chatMessageRepository.findRecentMessages(roomId, pageable)
        );

        Collections.reverse(messages);

        return messages.stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    public List<ChatMessageResponse> getMessagesBefore(Long roomId, Long messageId, int size) {
        Pageable pageable = PageRequest.of(0, normalizeSize(size));

        List<ChatMessage> messages = new ArrayList<>(
                chatMessageRepository.findMessagesBefore(roomId, messageId, pageable)
        );

        Collections.reverse(messages);

        return messages.stream()
                .map(ChatMessageResponse::from)
                .toList();
    }

    private int normalizeSize(int size) {
        if (size < 1) {
            return 50;
        }

        return Math.min(size, 100);
    }
}
