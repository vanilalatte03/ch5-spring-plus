package org.example.expert.domain.chat.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.expert.domain.chat.dto.request.ChatRoomCreateRequest;
import org.example.expert.domain.chat.dto.response.ChatMessageResponse;
import org.example.expert.domain.chat.dto.response.ChatRoomResponse;
import org.example.expert.domain.chat.service.ChatMessageService;
import org.example.expert.domain.chat.service.ChatRoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatRoomController {

    private final ChatRoomService chatRoomService;
    private final ChatMessageService chatMessageService;

    @PostMapping("/rooms")
    public ResponseEntity<ChatRoomResponse> createRoom(
            @Valid @RequestBody ChatRoomCreateRequest request
    ) {
        return ResponseEntity.ok(chatRoomService.createRoom(request));
    }

    @GetMapping("/rooms")
    public ResponseEntity<List<ChatRoomResponse>> getRooms() {
        return ResponseEntity.ok(chatRoomService.getRooms());
    }

    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getRecentMessages(
            @PathVariable Long roomId,
            @RequestParam(defaultValue = "50") int size
    ) {
        return ResponseEntity.ok(chatMessageService.getRecentMessages(roomId, size));
    }

    @GetMapping("/rooms/{roomId}/messages/before/{messageId}")
    public ResponseEntity<List<ChatMessageResponse>> getMessagesBefore(
            @PathVariable Long roomId,
            @PathVariable Long messageId,
            @RequestParam(defaultValue = "50") int size
    ) {
        return ResponseEntity.ok(chatMessageService.getMessagesBefore(roomId, messageId, size));
    }
}
