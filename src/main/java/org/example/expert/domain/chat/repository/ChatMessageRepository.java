package org.example.expert.domain.chat.repository;

import org.example.expert.domain.chat.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("""
            SELECT m
            FROM ChatMessage m
            JOIN FETCH m.chatRoom
            WHERE m.chatRoom.id = :roomId
            ORDER BY m.id DESC
            """)
    List<ChatMessage> findRecentMessages(
            @Param("roomId") Long roomId,
            Pageable pageable
    );

    @Query("""
            SELECT m
            FROM ChatMessage m
            JOIN FETCH m.chatRoom
            WHERE m.chatRoom.id = :roomId
              AND m.id < :messageId
            ORDER BY m.id DESC
            """)
    List<ChatMessage> findMessagesBefore(
            @Param("roomId") Long roomId,
            @Param("messageId") Long messageId,
            Pageable pageable
    );
}
