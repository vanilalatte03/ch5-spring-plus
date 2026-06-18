package org.example.expert.domain.chat.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ChatMessageSendRequest {

    @NotNull
    private Long roomId;

    @NotBlank
    @Size(max = 30)
    private String senderName;

    @NotBlank
    @Size(max = 1000)
    private String content;
}
